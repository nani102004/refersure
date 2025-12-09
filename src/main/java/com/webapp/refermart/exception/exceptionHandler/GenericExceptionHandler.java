package com.webapp.refermart.exception.exceptionHandler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.webapp.refermart.exception.constant.ExceptionHandlerConstants.SERVICE_ERROR_DEFAULT_MESSAGE;

@Slf4j
@RestControllerAdvice
@Order(3)
public class GenericExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGlobalException(final Exception ex) {
        log.error("An unexpected error occurred: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(SERVICE_ERROR_DEFAULT_MESSAGE, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
