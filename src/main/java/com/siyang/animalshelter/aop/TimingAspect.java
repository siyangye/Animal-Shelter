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
@Aspect      // AspectJ: this class holds advice
@Component   // Spring: create it as a bean. Without it, Spring never sees the aspect and nothing is intercepted.
public class TimingAspect {

    private final MethodTimingRecorder recorder;

    public TimingAspect(MethodTimingRecorder recorder) {
        this.recorder = recorder;
    }

    /** WHERE the advice runs: every public method of every class in the service package (and its sub-packages). */
    @Pointcut("execution(public * com.siyang.animalshelter.service..*.*(..))")
    public void serviceMethods() {
        // The body stays empty. The method is only a NAME for the expression.
    }

    /** Times every service call. The real method runs inside proceed(); exceptions are NOT caught. */
    @Around("serviceMethods()")
    public Object time(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.nanoTime();
        try {
            return pjp.proceed();   // runs the REAL service method
        } finally {
            // finally: a failed call is timed too
            recorder.recordTiming(nameOf(pjp), System.nanoTime() - start);
        }
    }

    /** Runs only when a service method threw an exception. It does not catch it: the caller still gets it. */
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "e")
    public void failed(JoinPoint jp, Throwable e) {
        recorder.recordFailure(nameOf(jp), e.getClass().getSimpleName());
    }

    /** Runs before each service method. It only watches: it cannot stop the call or change the result. */
    @Before("serviceMethods()")
    public void called(JoinPoint jp) {
        recorder.recordCall(nameOf(jp) + Arrays.toString(jp.getArgs()));
    }

    /** "AnimalService.findById": the class name and the method name of the call. Ready for you. */
    private static String nameOf(JoinPoint jp) {
        return jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName();
    }
}
