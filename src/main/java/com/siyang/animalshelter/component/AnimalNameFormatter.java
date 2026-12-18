package com.siyang.animalshelter.component;

import org.springframework.stereotype.Component;

/**
 * Makes animal names look the same everywhere: first letter upper case, the rest lower case.
 * Example: "kITTY" -> "Kitty".
 *
 * This is OUR OWN class, so we can put an annotation on it.
 */

@Component
public class AnimalNameFormatter {

    /** Returns null for null, "" for blank text, and the name with a capital first letter otherwise. */
    public String format(String name) {
        if (name == null) {
            return null;
        }
        if (name.isBlank()) {
            return "";
        }
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }
}
