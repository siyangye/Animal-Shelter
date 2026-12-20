package com.siyang.animalshelter.exception;

/** Thrown when the client sends a species we do not have. The handler turns it into 400 Bad Request. */
public class UnknownSpeciesException extends RuntimeException {

    public UnknownSpeciesException(String species) {
        super("Unknown species: " + species);
    }
}
