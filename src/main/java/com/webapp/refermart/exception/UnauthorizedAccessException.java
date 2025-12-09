package com.webapp.refermart.exception;

public class UnauthorizedAccessException extends ServiceException {

    public UnauthorizedAccessException(final String message) {
        super(message);
    }

    public UnauthorizedAccessException(final String message, final String userFriendlyMessage) {
        super(message, userFriendlyMessage);
    }

    public UnauthorizedAccessException(final String message, final Throwable cause, final String userFriendlyMessage) {
        super(message, cause, userFriendlyMessage);
    }
    
}
