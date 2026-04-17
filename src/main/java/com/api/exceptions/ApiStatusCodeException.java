package com.api.exceptions;

import lombok.Getter;

@Getter
public class ApiStatusCodeException extends AssertionError {

    private final int expectedStatusCode;
    private final int actualStatusCode;

    public ApiStatusCodeException(int expectedStatusCode, int actualStatusCode) {
        super(String.format("API status code mismatch: expected=%d, actual=%d", expectedStatusCode, actualStatusCode));
        this.expectedStatusCode = expectedStatusCode;
        this.actualStatusCode = actualStatusCode;
    }

    public boolean isServerError() {
        return actualStatusCode >= 500;
    }

    public boolean isTimeout() {
        return actualStatusCode == 408 || actualStatusCode == 504;
    }

    public boolean isRateLimited() {
        return actualStatusCode == 429;
    }

    public boolean isRetryable() {
        return isServerError() || isTimeout() || isRateLimited();
    }
}
