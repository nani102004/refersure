package com.webapp.refermart.exception;

import lombok.Getter;

/**
 * This class serves as a base class for all custom exceptions related to service operations. It provides a mechanism
 * for distinguishing between internal error messages and user-friendly messages (which can be safely exposed to the
 * client).
 * Fields:
 * message - The internal message for logging and debugging purposes, passed to the superclass {@link RuntimeException}
 * userFriendlyMessage - A human-readable error message that can be safely returned to the end-user in a response.
 * If no user-friendly message is specified, this field can be left as null.
 */

@Getter
public class ServiceException extends RuntimeException {

    private final String userFriendlyMessage;

    public ServiceException(final String message) {
        super(message);
        this.userFriendlyMessage = null;
    }

    public ServiceException(final String message, final String userFriendlyMessage) {
        super(message);
        this.userFriendlyMessage = userFriendlyMessage;
    }

    public ServiceException(final String message, final Throwable cause) {
        super(message, cause);
        this.userFriendlyMessage = null;
    }

    public ServiceException(final String message, final Throwable cause, final String userFriendlyMessage) {
        super(message, cause);
        this.userFriendlyMessage = userFriendlyMessage;
    }

}
