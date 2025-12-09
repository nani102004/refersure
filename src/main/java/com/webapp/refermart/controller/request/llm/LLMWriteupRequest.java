package com.webapp.refermart.controller.request.llm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LLMWriteupRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Domain is required")
    private String domain;

    @NotBlank(message = "Courses are required")
    private String courses;

    @NotBlank(message = "Colleges are required")
    private String colleges;

    @NotBlank(message = "Years of experience are required")
    private String yoe;

    private String companies;

    @NotBlank(message = "Skills are required")
    private String skills;
}