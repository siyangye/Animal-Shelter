package com.siyang.animalshelter.component;

import org.springframework.stereotype.Component;

/** Visits the adopter's home. A separate bean, like VetCheck, so that a test can control it. */
@Component
public class HomeCheck {

    public boolean passes(String adopterName) {
        // The real app would call a home-visit system here. In this exercise every home passes.
        return true;
    }
}
