package com.siyang.animalshelter.dto;

import org.springframework.http.HttpStatus;

/**
 * The JSON that EVERY error returns, so the client always sees the same shape:
 * {"status": 404, "error": "Not Found", "message": "No animal with id 99"}
 */
public record ErrorResponse(int status, String error, String message) {

    public static ErrorResponse of(HttpStatus status, String message) {
        return new ErrorResponse(status.value(), status.getReasonPhrase(), message);
    }
}
