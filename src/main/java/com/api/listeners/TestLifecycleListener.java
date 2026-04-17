package com.api.listeners;

import com.api.exceptions.ApiStatusCodeException;
import io.qameta.allure.Allure;
import lombok.extern.log4j.Log4j2;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

@Log4j2
public class TestLifecycleListener implements ITestListener {

    @Override
    public void onStart(ITestContext context) {
        log.info("========================================");
        log.info("SUITE START: {}", context.getName());
        log.info("========================================");
        copyAllureResources();
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info("----------------------------------------");
        log.info("TEST START: {}.{}", result.getTestClass().getRealClass().getSimpleName(),
                result.getMethod().getMethodName());
        log.info("Description: {}", result.getMethod().getDescription());
        log.info("----------------------------------------");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        String retryInfo = buildRetryInfo(result);
        log.info("TEST PASSED: {} ({}ms){}", result.getMethod().getMethodName(), durationMs, retryInfo);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        String testName = result.getMethod().getMethodName();

        extractApiStatusCodeException(result).ifPresentOrElse(
                apiEx -> logApiFailure(testName, durationMs, apiEx),
                () -> logAssertionFailure(testName, durationMs, result)
        );
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("TEST SKIPPED: {}", result.getMethod().getMethodName());
        Optional.ofNullable(result.getThrowable())
                .ifPresent(t -> {
                    log.warn("  → Skip reason: {}", t.getMessage());
                    Allure.addAttachment("Skip Reason", "text/plain", t.getMessage());
                });
    }

    @Override
    public void onFinish(ITestContext context) {
        int passedCount = context.getPassedTests().size();
        int failedCount = context.getFailedTests().size();
        int skippedCount = context.getSkippedTests().size();

        long apiStatusFailures = context.getFailedTests().getAllResults().stream()
                .filter(r -> extractApiStatusCodeException(r).isPresent())
                .count();
        long assertionFailures = failedCount - apiStatusFailures;

        log.info("========================================");
        log.info("SUITE FINISH: {} | Passed: {} | Failed: {} (API: {}, Assertion: {}) | Skipped: {}",
                context.getName(), passedCount, failedCount, apiStatusFailures, assertionFailures, skippedCount);
        log.info("========================================");
    }

    private void logApiFailure(String testName, long durationMs, ApiStatusCodeException apiEx) {
        String retryLabel = apiEx.isRetryable() ? " [RETRYABLE]" : " [NOT RETRYABLE]";
        log.error("TEST FAILED (API STATUS): {} ({}ms) — expected status {}, got {}{}",
                testName, durationMs,
                apiEx.getExpectedStatusCode(), apiEx.getActualStatusCode(), retryLabel);

        logApiErrorCategory(apiEx);

        Allure.addAttachment("API Status Mismatch",
                "text/plain",
                String.format("Expected: %d%nActual: %d%nRetryable: %s",
                        apiEx.getExpectedStatusCode(),
                        apiEx.getActualStatusCode(),
                        apiEx.isRetryable()));
    }

    private void logApiErrorCategory(ApiStatusCodeException apiEx) {
        Optional.of(apiEx)
                .filter(ApiStatusCodeException::isServerError)
                .ifPresent(ex -> log.error("  → Server error (5xx) — likely transient, retry recommended"));
        Optional.of(apiEx)
                .filter(ApiStatusCodeException::isTimeout)
                .ifPresent(ex -> log.error("  → Timeout — API did not respond in time"));
        Optional.of(apiEx)
                .filter(ApiStatusCodeException::isRateLimited)
                .ifPresent(ex -> log.error("  → Rate limited (429) — too many requests"));
    }

    private void logAssertionFailure(String testName, long durationMs, ITestResult result) {
        log.error("TEST FAILED (ASSERTION): {} ({}ms)", testName, durationMs);
        Optional.ofNullable(result.getThrowable())
                .ifPresent(t -> {
                    log.error("  → Failure reason: {}", t.getMessage());
                    Allure.addAttachment("Failure Details", "text/plain", t.getMessage());
                });
    }

    private Optional<ApiStatusCodeException> extractApiStatusCodeException(ITestResult result) {
        Throwable throwable = result.getThrowable();
        while (throwable != null) {
            Optional<ApiStatusCodeException> match = Optional.of(throwable)
                    .filter(ApiStatusCodeException.class::isInstance)
                    .map(ApiStatusCodeException.class::cast);
            if (match.isPresent()) {
                return match;
            }
            throwable = throwable.getCause();
        }
        return Optional.empty();
    }

    private String buildRetryInfo(ITestResult result) {
        int retryCount = result.getMethod().getCurrentInvocationCount() - 1;
        return retryCount > 0 ? String.format(" [after %d retry(s)]", retryCount) : "";
    }

    private void copyAllureResources() {
        Path allureResultsDir = Path.of("target", "allure-results");
        try {
            Files.createDirectories(allureResultsDir);

            copyClasspathResource("allure/environment.properties",
                    allureResultsDir.resolve("environment.properties"));
            copyClasspathResource("allure/categories.json",
                    allureResultsDir.resolve("categories.json"));

            log.info("Allure environment.properties and categories.json copied to {}", allureResultsDir);
        } catch (IOException e) {
            log.warn("Failed to copy Allure resources: {}", e.getMessage());
        }
    }

    private void copyClasspathResource(String resourcePath, Path targetPath) throws IOException {
        Optional.ofNullable(getClass().getClassLoader().getResourceAsStream(resourcePath))
                .ifPresentOrElse(
                        is -> copyStream(is, targetPath),
                        () -> log.warn("Allure resource not found on classpath: {}", resourcePath)
                );
    }

    private void copyStream(InputStream is, Path targetPath) {
        try (is) {
            Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.warn("Failed to copy resource to {}: {}", targetPath, e.getMessage());
        }
    }
}
