package com.siyang.animalshelter.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** When this exception leaves a controller, Spring answers with 404. (阶段 ④ 会换成 global handler) */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class AnimalNotFoundException extends RuntimeException {

    public AnimalNotFoundException(Long id) {
        super("No animal with id " + id);
    }
}
