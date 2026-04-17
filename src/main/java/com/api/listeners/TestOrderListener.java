package com.api.listeners;

import com.api.annotations.Order;
import lombok.extern.log4j.Log4j2;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;

import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Log4j2
public class TestOrderListener implements IMethodInterceptor {

    @Override
    public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
        List<IMethodInstance> sorted = methods.stream()
                .sorted(Comparator.comparingInt(this::getOrderValue))
                .toList();

        log.info("=== Test Execution Order for [{}] ===", context.getName());
        sorted.stream()
                .map(m -> m.getMethod().getConstructorOrMethod().getMethod())
                .forEachOrdered(m -> log.info("  Order {} -> {}",
                        getOrderValue(m), m.getName()));

        return sorted;
    }

    private int getOrderValue(IMethodInstance instance) {
        return getOrderValue(instance.getMethod().getConstructorOrMethod().getMethod());
    }

    private int getOrderValue(Method method) {
        return Optional.ofNullable(method.getAnnotation(Order.class))
                .map(Order::value)
                .orElse(Integer.MAX_VALUE);
    }
}
