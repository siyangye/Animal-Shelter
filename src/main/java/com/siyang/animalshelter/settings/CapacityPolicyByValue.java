package com.siyang.animalshelter.settings;

/**
 * Reads settings with @Value (one setting = one @Value).
 * It is not a @Component: the test creates it by hand.
 */
public class CapacityPolicyByValue {

    private final int defaultCapacity;
    private final int waitlistLimit;
    private final int maxVisitors;

    // TODO(you) 8b-1: put @Value on each parameter.
    //   defaultCapacity -> the setting shelter.default-capacity
    //   waitlistLimit   -> the setting shelter.waitlist-limit
    //   maxVisitors     -> the setting shelter.max-visitors. This key is NOT in application.properties:
    //                      give it the default value 5 (syntax: "${key:default}").
    public CapacityPolicyByValue(int defaultCapacity, int waitlistLimit, int maxVisitors) {
        this.defaultCapacity = defaultCapacity;
        this.waitlistLimit = waitlistLimit;
        this.maxVisitors = maxVisitors;
    }

    /** The requested capacity, or the default one when nothing (or a number below 1) is requested. */
    public int capacityFor(Integer requested) {
        return requested == null || requested < 1 ? defaultCapacity : requested;
    }

    public int waitlistLimit() {
        return waitlistLimit;
    }

    public int maxVisitors() {
        return maxVisitors;
    }
}
