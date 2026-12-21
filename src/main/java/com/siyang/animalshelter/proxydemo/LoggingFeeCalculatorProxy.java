package com.siyang.animalshelter.proxydemo;

import java.util.List;

/**
 * 11a-1: a PROXY written by hand (the Proxy design pattern).
 * It implements the same interface as the real object, holds the real object, and adds behaviour around each call.
 *
 * Log words (exactly these): "before feeFor", "after feeFor", "failed feeFor" and the same three for totalFor.
 *   - before: write it, then call the real object
 *   - after: write it when the real call returned
 *   - failed: write it when the real call threw a RuntimeException, then throw the SAME exception again
 */
public class LoggingFeeCalculatorProxy implements FeeCalculator {

    private final FeeCalculator target;   // the real object
    private final List<String> log;       // where the words go

    public LoggingFeeCalculatorProxy(FeeCalculator target, List<String> log) {
        this.target = target;
        this.log = log;
    }

    @Override
    public int feeFor(String species, int age) {
        log.add("before feeFor");
        try {
            int result = target.feeFor(species, age);
            log.add("after feeFor");
            return result;
        } catch (RuntimeException e) {
            log.add("failed feeFor");
            throw e;   // the SAME exception: the caller must not see a difference
        }
    }

    @Override
    public int totalFor(List<String> species, int age) {
        log.add("before totalFor");
        try {
            int result = target.totalFor(species, age);
            log.add("after totalFor");
            return result;
        } catch (RuntimeException e) {
            log.add("failed totalFor");
            throw e;   // the SAME exception: the caller must not see a difference
        }
    }
}
