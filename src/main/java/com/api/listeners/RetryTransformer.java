package com.api.listeners;

import com.api.annotations.RetryOnStatusCode;
import lombok.extern.log4j.Log4j2;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

@Log4j2
public class RetryTransformer implements IAnnotationTransformer {

    @SuppressWarnings({"rawtypes"})
    @Override
    public void transform(ITestAnnotation annotation, Class testClass,
                          Constructor testConstructor, Method testMethod) {
        Optional.ofNullable(testMethod)
                .map(m -> m.getAnnotation(RetryOnStatusCode.class))
                .ifPresentOrElse(
                        retryConfig -> {
                            annotation.setRetryAnalyzer(ApiRetryAnalyzer.class);
                            log.debug("Applied ApiRetryAnalyzer to {}.{} (maxRetries={}, delay={}ms, codes={})",
                                    Optional.ofNullable(testClass).map(Class::getSimpleName).orElse("?"),
                                    testMethod.getName(),
                                    retryConfig.maxRetries(),
                                    retryConfig.delayMs(),
                                    retryConfig.retryableStatusCodes());
                        },
                        () -> annotation.setRetryAnalyzer(RetryAnalyzer.class)
                );
    }
}
