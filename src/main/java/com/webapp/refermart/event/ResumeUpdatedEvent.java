package com.webapp.refermart.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class ResumeUpdatedEvent {
    private final String userId;
    private final String resumeId;
    private final Integer resumeScore;
}
