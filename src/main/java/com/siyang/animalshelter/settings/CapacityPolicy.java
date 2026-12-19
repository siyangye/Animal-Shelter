package com.siyang.animalshelter.settings;

/**
 * The same job as CapacityPolicyByValue, but it receives the typed ShelterProperties object.
 * Compare the two constructors: one parameter instead of three @Value.
 * It is not a @Component: the test creates it by hand.
 */
public class CapacityPolicy {

    private final ShelterProperties properties;

    public CapacityPolicy(ShelterProperties properties) {
        this.properties = properties;
    }

    public int capacityFor(Integer requested) {
        return requested == null || requested < 1 ? properties.defaultCapacity() : requested;
    }
}
