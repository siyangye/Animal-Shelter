package com.siyang.animalshelter.proxydemo;

import java.util.List;

/** The REAL object. It has the business logic and knows nothing about logging or proxies. */
public class RealFeeCalculator implements FeeCalculator {

    @Override
    public int feeFor(String species, int age) {
        if (age < 0) {
            throw new IllegalArgumentException("age must be 0 or more");
        }
        int base = switch (species) {
            case "Cat" -> 50;
            case "Dog" -> 80;
            default -> throw new IllegalArgumentException("Unknown species: " + species);
        };
        return age < 1 ? base + 20 : base;
    }

    @Override
    public int totalFor(List<String> species, int age) {
        int sum = 0;
        for (String s : species) {
            sum += this.feeFor(s, age);   // "this" = the real object. Remember this line for 11a-6.
        }
        return sum;
    }
}
