package com.webapp.refermart.exception.exceptionResolver;

import com.webapp.refermart.exception.ServiceException;

public interface ExceptionResolver {

    /**
     * Resolves exceptions, handling or transforming them into a service exception
     *
     * @param message   Internal message for logging purposes.
     * @param exception The cause of the exception.
     * @return A ServiceException instance with a generated user-friendly message.
     */
    default ServiceException resolveException(String message, Exception exception) {
        return new ServiceException(message, exception);
    }

    /**
     * Resolves exceptions, handling or transforming them into a service exception
     *
     * @param message             Internal message for logging purposes.
     * @param exception           The cause of the exception.
     * @param userFriendlyMessage Message that is safe to return to the end user.
     * @return A ServiceException instance with the specified user-friendly message.
     */
    default ServiceException resolveException(String message, Exception exception, String userFriendlyMessage) {
        return new ServiceException(message, exception, userFriendlyMessage);
    }

}
