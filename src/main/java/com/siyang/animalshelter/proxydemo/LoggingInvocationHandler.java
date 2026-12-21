package com.siyang.animalshelter.proxydemo;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * 11a-2: ONE handler for ANY method. Java calls invoke(...) every time someone calls a method on the dynamic proxy.
 * (The hand-written proxy of 11a-1 needs new code for every method. This one does not.)
 *
 * Log words: "before <method name>", "after <method name>", "failed <method name>".
 * Use method.getName() for the name.
 */
public class LoggingInvocationHandler implements InvocationHandler {

    private final Object target;
    private final List<String> log;

    public LoggingInvocationHandler(Object target, List<String> log) {
        this.target = target;
        this.log = log;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String name = method.getName();
        log.add("before " + name);
        try {
            Object result = method.invoke(target, args);   // reflection: call the same method on the real object
            log.add("after " + name);
            return result;
        } catch (InvocationTargetException e) {
            // Reflection wraps the real exception. Unwrap it, so the caller sees the ORIGINAL exception.
            log.add("failed " + name);
            throw e.getCause();
        }
    }
}
