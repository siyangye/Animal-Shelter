package com.siyang.animalshelter.proxydemo;

import java.lang.reflect.Proxy;
import java.util.List;

public final class Proxies {

    private Proxies() {
    }

    /**
     * TODO(you) 11a-3: build a DYNAMIC proxy: Java creates a class at run time that implements FeeCalculator
     * and sends every call to your LoggingInvocationHandler.
     * Use Proxy.newProxyInstance(classLoader, interfaces, handler).
     *   classLoader: target.getClass().getClassLoader()
     *   interfaces:  new Class<?>[] { FeeCalculator.class }
     *   handler:     new LoggingInvocationHandler(target, log)
     * The result must be cast to FeeCalculator.
     */
    public static FeeCalculator logging(FeeCalculator target, List<String> log) {
        throw new UnsupportedOperationException("TODO 11a-3");
    }
}
