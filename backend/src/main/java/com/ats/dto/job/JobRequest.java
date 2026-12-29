package com.ats.dto.job;

import com.ats.entity.enums.EmploymentType;
import com.ats.entity.enums.JobStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record JobRequest(
    @NotBlank(message = "Job title is required")
    @Size(max = 160)
    String title,

    @NotBlank(message = "Job description is required")
    String description,

    @NotBlank(message = "Location is required")
    @Size(max = 120)
    String location,

    @NotNull(message = "Employment type is required")
    EmploymentType employmentType,

    @Min(0)
    int minExperience,

    Integer maxExperience,
    BigDecimal salaryMin,
    BigDecimal salaryMax,
    JobStatus status,

    @Valid
    List<JobSkillRequest> requiredSkills
) {}
