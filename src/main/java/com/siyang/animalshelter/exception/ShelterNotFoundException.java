package com.siyang.animalshelter.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class ShelterNotFoundException extends RuntimeException {

    public ShelterNotFoundException(Long id) {
        super("No shelter with id " + id);
    }
}
