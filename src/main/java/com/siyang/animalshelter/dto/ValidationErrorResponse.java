package com.siyang.animalshelter.dto;

import java.util.Map;

/**
 * The 400 body when a request body fails validation. Same first three fields as ErrorResponse,
 * plus fieldErrors: field name -> reason, for example {"species": "must not be blank"}.
 */
public record ValidationErrorResponse(int status, String error, String message, Map<String, String> fieldErrors) {

    public static ValidationErrorResponse of(String message, Map<String, String> fieldErrors) {
        return new ValidationErrorResponse(400, "Bad Request", message, fieldErrors);
    }
}
