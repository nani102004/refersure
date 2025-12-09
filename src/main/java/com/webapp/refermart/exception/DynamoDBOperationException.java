package com.webapp.refermart.exception;

public class DynamoDBOperationException extends ServiceException {

    public DynamoDBOperationException(final String message, final Throwable cause) {
        super(message, cause);
    }

    public DynamoDBOperationException(final String message, final Throwable cause, final String userFriendlyMessage) {
        super(message, cause, userFriendlyMessage);
    }

}
