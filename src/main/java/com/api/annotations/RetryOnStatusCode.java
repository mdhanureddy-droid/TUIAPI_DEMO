package com.api.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RetryOnStatusCode {
    int maxRetries() default 3;
    long delayMs() default 2000;
    int[] retryableStatusCodes() default {500, 502, 503, 504, 408, 429};
}
