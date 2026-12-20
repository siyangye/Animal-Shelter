package com.siyang.animalshelter.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class AnimalNotFoundException extends RuntimeException {

    public AnimalNotFoundException(Long id) {
        super("No animal with id " + id);
    }
}
