package com.siyang.animalshelter.proxydemo;

import java.util.List;

/** Calculates the adoption fee. The client code only knows THIS interface. */
public interface FeeCalculator {

    /** Cat 50, Dog 80, plus 20 for an animal younger than 1 year. Throws IllegalArgumentException for a bad age or species. */
    int feeFor(String species, int age);

    /** The total fee for several animals of the same age. */
    int totalFor(List<String> species, int age);
}
