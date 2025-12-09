package com.webapp.refermart.exception;

public class InvalidInputException extends ServiceException {

    public InvalidInputException(final String message) {
        super(message);
    }

    public InvalidInputException(final String message, final String userFriendlyMessage) {
        super(message, userFriendlyMessage);
    }

    public InvalidInputException(final String message, final Throwable cause, final String userFriendlyMessage) {
        super(message, cause, userFriendlyMessage);
    }
}
