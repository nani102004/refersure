package com.webapp.refermart.exception.exceptionHandler;

import com.webapp.refermart.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Optional;

import static com.webapp.refermart.exception.constant.ExceptionHandlerConstants.SERVICE_ERROR_DEFAULT_MESSAGE;

@Slf4j
@RestControllerAdvice
@Order(2)
public class ServiceErrorExceptionHandler {

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<String> handleServiceException(final ServiceException ex) {
        log.error(ex.getMessage(), ex);
        final String responseErrorMessage = Optional.ofNullable(ex.getUserFriendlyMessage())
                .filter(StringUtils::isNotBlank)
                .orElse(SERVICE_ERROR_DEFAULT_MESSAGE);
        return new ResponseEntity<>(responseErrorMessage, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
