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
        // TODO(you) 11a-2:
        //   1. log "before <name>"
        //   2. call the real method:  method.invoke(target, args)    <- this is reflection
        //   3. log "after <name>" and return the result
        //   4. If the real method throws, reflection WRAPS the exception in InvocationTargetException.
        //      Catch it, log "failed <name>", and throw e.getCause() so the caller sees the ORIGINAL exception.
        throw new UnsupportedOperationException("TODO 11a-2");
    }
}
