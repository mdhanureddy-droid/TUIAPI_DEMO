package com.api.listeners;

import com.api.exceptions.ApiStatusCodeException;
import com.api.utils.ConfigManager;
import lombok.extern.log4j.Log4j2;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.util.Optional;

@Log4j2
public class RetryAnalyzer implements IRetryAnalyzer {

    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        int maxRetry = ConfigManager.getRetryCount();

        return Optional.of(result)
                .filter(r -> retryCount < maxRetry)
                .flatMap(this::extractApiStatusCodeException)
                .map(apiEx -> performRetry(result, apiEx, maxRetry))
                .orElse(false);
    }

    private boolean performRetry(ITestResult result, ApiStatusCodeException apiEx, int maxRetry) {
        retryCount++;
        log.warn("Retrying test [{}] — API returned status {} (expected {}). Attempt {}/{}",
                result.getMethod().getMethodName(),
                apiEx.getActualStatusCode(),
                apiEx.getExpectedStatusCode(),
                retryCount, maxRetry);

        long retryDelay = Long.parseLong(ConfigManager.get("retry.delay"));
        sleepBeforeRetry(retryDelay);
        return true;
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

    private void sleepBeforeRetry(long delayMs) {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
