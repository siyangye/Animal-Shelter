package com.siyang.animalshelter.settings;

import org.springframework.beans.factory.annotation.Value;

/**
 * Reads settings with @Value (one setting = one @Value).
 * It is not a @Component: the test creates it by hand.
 */
public class CapacityPolicyByValue {

    private final int defaultCapacity;
    private final int waitlistLimit;
    private final int maxVisitors;

    // One setting = one @Value. "${key:default}" uses the default when the key is missing (maxVisitors is not in the file).
    public CapacityPolicyByValue(@Value("${shelter.default-capacity}") int defaultCapacity,
                                 @Value("${shelter.waitlist-limit}") int waitlistLimit,
                                 @Value("${shelter.max-visitors:5}") int maxVisitors) {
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
