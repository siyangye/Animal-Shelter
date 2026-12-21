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
        // TODO(you) 11a-1: log, delegate to target, log, return. On RuntimeException: log "failed feeFor" and rethrow.
        throw new UnsupportedOperationException("TODO 11a-1");
    }

    @Override
    public int totalFor(List<String> species, int age) {
        // TODO(you) 11a-1: the same, with the word "totalFor".
        throw new UnsupportedOperationException("TODO 11a-1");
    }
}
