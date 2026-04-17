package com.api.listeners;

import com.api.annotations.RetryOnStatusCode;
import com.api.exceptions.ApiStatusCodeException;
import lombok.extern.log4j.Log4j2;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.stream.IntStream;

@Log4j2
public class ApiRetryAnalyzer implements IRetryAnalyzer {

    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        Method method = result.getMethod().getConstructorOrMethod().getMethod();

        return Optional.ofNullable(method.getAnnotation(RetryOnStatusCode.class))
                .filter(config -> retryCount < config.maxRetries())
                .flatMap(config -> extractStatusCodeException(result)
                        .filter(apiEx -> isRetryableCode(apiEx.getActualStatusCode(), config.retryableStatusCodes()))
                        .map(apiEx -> performRetry(method, apiEx, config)))
                .orElse(false);
    }

    private boolean isRetryableCode(int actualStatusCode, int[] retryableStatusCodes) {
        return IntStream.of(retryableStatusCodes).anyMatch(code -> code == actualStatusCode);
    }

    private boolean performRetry(Method method, ApiStatusCodeException apiEx, RetryOnStatusCode config) {
        retryCount++;
        log.warn("Test [{}] failed with retryable status code {}. Retry attempt {}/{} after {}ms delay",
                method.getName(), apiEx.getActualStatusCode(), retryCount, config.maxRetries(), config.delayMs());
        sleepBeforeRetry(config.delayMs());
        return true;
    }

    private Optional<ApiStatusCodeException> extractStatusCodeException(ITestResult result) {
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

    private void sleepBeforeRetry(long delayMs) {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Retry delay interrupted");
        }
    }
}
