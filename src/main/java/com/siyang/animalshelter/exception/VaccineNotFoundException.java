package com.siyang.animalshelter.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class VaccineNotFoundException extends RuntimeException {

    public VaccineNotFoundException(Long id) {
        super("No vaccine with id " + id);
    }
}
