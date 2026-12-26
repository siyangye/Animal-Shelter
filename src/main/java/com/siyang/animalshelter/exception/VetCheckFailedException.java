package com.siyang.animalshelter.exception;

/**
 * The vet says no. This is a CHECKED exception (it extends Exception, not RuntimeException):
 * the compiler forces the caller to handle it. Spring treats it in a surprising way inside a transaction.
 */
public class VetCheckFailedException extends Exception {

    public VetCheckFailedException(String message) {
        super(message);
    }
}
