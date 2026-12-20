package com.siyang.animalshelter.exception;

/** Thrown when a shelter already has as many animals as its capacity. The handler turns it into 409 Conflict. */
public class ShelterFullException extends RuntimeException {

    public ShelterFullException(Long shelterId, int capacity) {
        super("Shelter " + shelterId + " is full (capacity " + capacity + ")");
    }
}
