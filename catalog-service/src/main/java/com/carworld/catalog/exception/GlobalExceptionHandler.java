package com.carworld.catalog.exception;

import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError badRequest(IllegalArgumentException exception) {
        log.warn("Catalog request rejected: {}", exception.getMessage());
        return new ApiError("bad_request", exception.getMessage());
    }

    @ExceptionHandler(CarNotFoundException.class)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ApiError carNotFoundExceptionHandler(CarNotFoundException ex) {
        log.warn("Catalog vehicle lookup failed: {}", ex.getMessage());
        return new ApiError("Not Content", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiError unexpectedException(Exception exception) {
        log.error("Unexpected error while handling a catalog request", exception);
        return new ApiError("internal_error", "An unexpected error occurred");
    }

    public record ApiError(String status, String message) {}


}
