package com.webapp.refermart.controller.response;

import com.webapp.refermart.model.ddb.Investigation;
import com.webapp.refermart.model.ddb.Resume;
import com.webapp.refermart.model.ddb.UserProfile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class InvestigationDTO {
    private Investigation investigation;
    private UserProfile userProfile;
    private Resume resume;
}
