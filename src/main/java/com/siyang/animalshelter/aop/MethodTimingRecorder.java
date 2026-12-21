package com.siyang.animalshelter.aop;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A notebook that the aspect writes into. Tests read it. (A real app would write to a log or a metrics system.)
 * Method names look like "AnimalService.findById".
 */
@Component
public class MethodTimingRecorder {

    /** One measured call. */
    public record Timing(String method, long nanos) {
    }

    private final List<Timing> timings = new CopyOnWriteArrayList<>();
    private final List<String> calls = new CopyOnWriteArrayList<>();
    private final List<String> failures = new CopyOnWriteArrayList<>();

    /** How long a call took. */
    public void recordTiming(String method, long nanos) {
        timings.add(new Timing(method, nanos));
    }

    /** A call started. The text is the method name plus the arguments, for example "AnimalService.findById[5]". */
    public void recordCall(String callWithArguments) {
        calls.add(callWithArguments);
    }

    /** A call ended with an exception. Stored as "AnimalService.findById -> AnimalNotFoundException". */
    public void recordFailure(String method, String exceptionName) {
        failures.add(method + " -> " + exceptionName);
    }

    public List<Timing> timings() {
        return List.copyOf(timings);
    }

    public List<String> calls() {
        return List.copyOf(calls);
    }

    public List<String> failures() {
        return List.copyOf(failures);
    }

    public void clear() {
        timings.clear();
        calls.clear();
        failures.clear();
    }
}
