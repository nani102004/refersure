package com.webapp.refermart.model;

public enum Status {
    MATCHING,
    ASSIGNED,
    COMPLETED,
    REQUEST_ALREADY_PROCESSED,
    WITHDRAWN,
    RETRIES_EXCEEDED,
    SLA_BREACHED,
    UNFIT,
    JOB_EXPIRED,
    REFERRER_UNAVAILABLE,
}
