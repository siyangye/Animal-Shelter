package com.siyang.animalshelter.exception;

import com.siyang.animalshelter.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * ONE place that turns exceptions into HTTP responses.
 * Before: each exception class had its own @ResponseStatus, and the response had no body.
 * Now: every error returns the same ErrorResponse JSON.
 */
// TODO(you) 9a-1: make Spring use this class as a global handler for ALL controllers. One annotation on the class.
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // TODO(you) 9a-2: handle AnimalNotFoundException, ShelterNotFoundException and VaccineNotFoundException
    //   in this ONE method. Answer 404 with ErrorResponse.of(HttpStatus.NOT_FOUND, e.getMessage()).
    //   Hint: @ExceptionHandler can take several exception classes: @ExceptionHandler({A.class, B.class})
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException e) {
        throw new UnsupportedOperationException("TODO 9a-2");
    }

    // TODO(you) 9a-3: handle UnknownSpeciesException -> 400 Bad Request.
    public ResponseEntity<ErrorResponse> handleUnknownSpecies(UnknownSpeciesException e) {
        throw new UnsupportedOperationException("TODO 9a-3");
    }

    // TODO(you) 9a-4: handle ShelterFullException -> 409 Conflict.
    public ResponseEntity<ErrorResponse> handleShelterFull(ShelterFullException e) {
        throw new UnsupportedOperationException("TODO 9a-4");
    }

    // TODO(you) 9a-5: the safety net. Handle ANY other Exception -> 500 with the FIXED message "Internal server error".
    //   Never put e.getMessage() in the response: it can show secrets (SQL, file paths) to the client.
    //   Write the real exception in the log instead: log.error("Unexpected error", e);
    //   After you finish, run ALL tests. Two tests in ErrorHandlingTest may turn red. Find out why and fix it.
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        throw new UnsupportedOperationException("TODO 9a-5");
    }
}
