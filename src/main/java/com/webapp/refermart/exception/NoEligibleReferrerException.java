package com.webapp.refermart.exception;

public class NoEligibleReferrerException extends ServiceException {
    
    public NoEligibleReferrerException(String message) {
        super(message, "No eligible referrers available at this time");
    }

    public NoEligibleReferrerException(String message, String userFriendlyMessage) {
        super(message, userFriendlyMessage);
    }
}