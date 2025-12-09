package com.webapp.refermart.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ContextKey {
    APPLICATION_ID("application_id"),
    REFERRER_ID("referrer_id"),
    CANDIDATE_ID("candidate_id");

    private final String key;
}
