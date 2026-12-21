package com.siyang.animalshelter.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Stage 6, step 11b: Spring AOP. The same idea as the dynamic proxy of 11a,
 * but Spring builds the proxy for you, and you only write the "around" code.
 *
 * Words:
 *   aspect    = a class that holds cross-cutting code (here: timing and logging)
 *   advice    = one piece of that code (a method with @Before, @Around, ...)
 *   pointcut  = WHERE the advice runs (which methods)
 *   join point = one real method call that matches a pointcut
 *
 * Goal: every public method of every class in the package com.siyang.animalshelter.service gets
 * measured and logged, and the service code does not change at all.
 * (All imports you need are already here.)
 */
// TODO(you) 11b-1: two annotations on this class. One says "this is an aspect" (AspectJ). The other makes Spring create it as a bean.
//   Think: what happens if you forget the second one?


public class TimingAspect {

    private final MethodTimingRecorder recorder;

    public TimingAspect(MethodTimingRecorder recorder) {
        this.recorder = recorder;
    }

    // TODO(you) 11b-2: make this a named POINTCUT: all public methods of all classes in com.siyang.animalshelter.service
    //   (and in sub-packages). Annotation: @Pointcut("execution(...)").
    //   Form: execution(<modifier> <return type> <package>..<class>.<method>(<args>))   .. means "any sub-package / any arguments"
    //   Hint:  public methods, any return type (*), package com.siyang.animalshelter.service.. , any class and method (*), any arguments (..)
    public void serviceMethods() {
        // The body stays empty. The method is only a NAME for the expression.
    }

    // TODO(you) 11b-3: an @Around advice on serviceMethods(). It receives a ProceedingJoinPoint.
    //   1. take the start time: System.nanoTime()
    //   2. call pjp.proceed()      <- this runs the REAL service method. If you forget it, the service never runs!
    //   3. return what proceed() returned. Do NOT catch exceptions: they must reach the caller unchanged.
    //   4. in a finally block: recorder.recordTiming(nameOf(pjp), System.nanoTime() - start)   (so a failed call is timed too)
    public Object time(ProceedingJoinPoint pjp) throws Throwable {
        throw new UnsupportedOperationException("TODO 11b-3");
    }

    // TODO(you) 11b-4: an @AfterThrowing advice on serviceMethods(): it runs only when the service method threw an exception.
    //   The annotation needs  throwing = "e"  so that Spring puts the exception into the parameter named e.
    //   Record: recorder.recordFailure(nameOf(jp), e.getClass().getSimpleName())
    public void failed(JoinPoint jp, Throwable e) {
    }

    // TODO(you) 11b-5: a @Before advice on serviceMethods(): it runs before the service method.
    //   Record: recorder.recordCall(nameOf(jp) + Arrays.toString(jp.getArgs()))      for example  "AnimalService.findById[5]"
    public void called(JoinPoint jp) {
    }

    /** "AnimalService.findById": the class name and the method name of the call. Ready for you. */
    private static String nameOf(JoinPoint jp) {
        return jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName();
    }
}
