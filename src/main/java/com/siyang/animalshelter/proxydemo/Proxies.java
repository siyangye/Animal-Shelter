package com.siyang.animalshelter.proxydemo;

import java.lang.reflect.Proxy;
import java.util.List;

public final class Proxies {

    private Proxies() {
    }

    /**
     * Builds a DYNAMIC proxy: Java creates a class at run time that implements FeeCalculator
     * and sends every call to LoggingInvocationHandler.
     */
    public static FeeCalculator logging(FeeCalculator target, List<String> log) {
        return (FeeCalculator) Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                new Class<?>[]{FeeCalculator.class},
                new LoggingInvocationHandler(target, log));
    }
}
