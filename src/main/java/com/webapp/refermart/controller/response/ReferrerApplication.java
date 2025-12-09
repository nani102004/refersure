package com.webapp.refermart.controller.response;

import com.webapp.refermart.model.Discipline;
import com.webapp.refermart.model.Status;
import lombok.Builder;

import java.util.List;

@Builder
public record ReferrerApplication(
    String applicationId,
    String applicationReferenceId,
    String companyId,
    Status status,
    String jobLink,
    String resumeUrl,
    String writeUp,
    String name,
    String emailId,
    String phoneNumber,
    Discipline discipline,
    String linkedInUrl,
    Double totalYearsOfExperience,
    Integer resumeScore,
    List<String> companies,
    List<String> institutes,
    List<String> skills,
    List<String> socials,
    List<Education> education,
    List<Experience> experience,
    List<Project> projects,
    Long createdAt
) {

    @Builder
    public record Education(
        String degree,
        String institute,
        String location,
        String start_date,
        String end_date,
        String grades
    ) {}

    @Builder
    public record Experience(
        String role,
        String company,
        String location,
        String start_date,
        String end_date,
        String description,
        Integer total_months_worked
    ) {}

    @Builder
    public record Project(
        String name,
        List<String> skills_or_tech_used,
        String description
    ) {}
}
