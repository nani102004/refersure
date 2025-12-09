package com.webapp.refermart.exception.exceptionHandler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.UnauthorizedAccessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.Errors;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.webapp.refermart.exception.constant.ExceptionHandlerConstants.CLIENT_ERROR_DEFAULT_MESSAGE;
import static com.webapp.refermart.exception.constant.ExceptionHandlerConstants.UNAUTHORIZED_ACCESS_DEFAULT_MESSAGE;

@Slf4j
@RestControllerAdvice
@Order(1)
public class ClientErrorExceptionHandler {

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<String> handleInvalidInputException(final InvalidInputException ex) {
        log.error("Bad request: {}", ex.getMessage(), ex);
        final String responseErrorMessage = Optional.ofNullable(ex.getUserFriendlyMessage())
                .filter(StringUtils::isNotBlank)
                .orElse(CLIENT_ERROR_DEFAULT_MESSAGE);
        return new ResponseEntity<>(responseErrorMessage, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UnauthorizedAccessException.class)
    public ResponseEntity<String> handleUnauthorizedAccessException(final UnauthorizedAccessException ex) {
        log.error("Unauthorized Access: {}", ex.getMessage(), ex);
        final String responseErrorMessage = Optional.ofNullable(ex.getUserFriendlyMessage())
                .filter(StringUtils::isNotBlank)
                .orElse(UNAUTHORIZED_ACCESS_DEFAULT_MESSAGE);
        return new ResponseEntity<>(responseErrorMessage, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<String>> handleMethodArgumentNotValidException(
            final MethodArgumentNotValidException ex) {
        List<String> fieldErrors = Optional.ofNullable(ex)
                .map(BindException::getBindingResult)
                .map(Errors::getFieldErrors)
                .stream()
                .flatMap(List::stream)
                .map(error -> String.format("%s %s", error.getField(), error.getDefaultMessage()))
                .collect(Collectors.toList());
        log.error("Bad request: {}", fieldErrors, ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(fieldErrors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleHttpMessageNotReadableException(final HttpMessageNotReadableException ex) {
        log.error("Bad request: {}", ex.getMessage(), ex);
        return new ResponseEntity<>(CLIENT_ERROR_DEFAULT_MESSAGE, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<String> handleJsonProcessingException(JsonProcessingException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Invalid JSON: " + ex.getOriginalMessage());
    }
}
