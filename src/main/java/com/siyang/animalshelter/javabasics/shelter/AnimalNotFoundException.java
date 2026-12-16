package com.siyang.animalshelter.javabasics.shelter;

/**
 * EXAMPLE: an UNCHECKED exception (extends RuntimeException).
 *
 * Thrown when code asks for an animal that is not in the shelter.
 * This is a mistake of the CALLER (a wrong name), so it is unchecked:
 * the compiler does not force anyone to catch it.
 */
public class AnimalNotFoundException extends RuntimeException {

    public AnimalNotFoundException(String name) {
        super("No animal named " + name);     // pass the message to RuntimeException -> getMessage()
    }
}
