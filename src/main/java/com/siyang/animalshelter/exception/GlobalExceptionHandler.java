package com.siyang.animalshelter.exception;

import com.siyang.animalshelter.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * ONE place that turns exceptions into HTTP responses.
 * Before: each exception class had its own @ResponseStatus, and the response had no body.
 * Now: every error returns the same ErrorResponse JSON.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** One method for all three "not found" exceptions. They share the parent type RuntimeException. */
    @ExceptionHandler({AnimalNotFoundException.class, ShelterNotFoundException.class, VaccineNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(HttpStatus.NOT_FOUND, e.getMessage()));
    }

    /** The client sent a species we do not know: this is the client's mistake, so 400. */
    @ExceptionHandler(UnknownSpeciesException.class)
    public ResponseEntity<ErrorResponse> handleUnknownSpecies(UnknownSpeciesException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(HttpStatus.BAD_REQUEST, e.getMessage()));
    }

    /** The request is valid, but the shelter state does not allow it (no space): 409 Conflict. */
    @ExceptionHandler(ShelterFullException.class)
    public ResponseEntity<ErrorResponse> handleShelterFull(ShelterFullException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(HttpStatus.CONFLICT, e.getMessage()));
    }

    /**
     * Safety net for any other exception: 500 with a FIXED message.
     * The real error goes to the log only, because e.getMessage() can show secrets (SQL, file paths).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("Unexpected error", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"));
    }

    // TODO(you) 9b-4: a request body that fails validation throws MethodArgumentNotValidException.
    //   The parent class already has a method for it: override handleMethodArgumentNotValid(...) (look at its signature).
    //   Return 400 with a ValidationErrorResponse (already written in dto/):
    //     message = "Validation failed", fieldErrors = field name -> reason.
    //   Get the errors from ex.getBindingResult().getFieldErrors().
    //   Careful: one field can have 2 errors at once (for example blank AND too long). A Map cannot hold the same key twice.
    //   Do not put ex.getMessage() in the body: it lists Java class names.

    // TODO(you) 9b-6: a failed @Validated check on a path variable throws ConstraintViolationException
    //   (jakarta.validation). Add an @ExceptionHandler for it: 400 with an ErrorResponse.
    //   Build the message from e.getConstraintViolations() (each one has getMessage()).

    /**
     * Spring's own errors (bad JSON 400, unknown URL 404, wrong method 405, ...) already have the right status.
     * The parent class handles them. Here we only change the body to our ErrorResponse shape.
     * We use the standard reason text, not e.getMessage(), so no parser details reach the client.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception e, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        HttpStatus status = HttpStatus.valueOf(statusCode.value());
        return new ResponseEntity<>(ErrorResponse.of(status, status.getReasonPhrase()), headers, statusCode);
    }
}
