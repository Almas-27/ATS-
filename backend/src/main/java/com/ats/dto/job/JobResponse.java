package com.ats.dto.job;

import com.ats.entity.enums.EmploymentType;
import com.ats.entity.enums.JobStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record JobResponse(
    Long id,
    Long recruiterId,
    String recruiterName,
    String companyName,
    String title,
    String description,
    String location,
    EmploymentType employmentType,
    int minExperience,
    Integer maxExperience,
    BigDecimal salaryMin,
    BigDecimal salaryMax,
    JobStatus status,
    List<JobSkillResponse> requiredSkills,
    long applicationCount,
    Instant createdAt,
    Instant updatedAt
) {}
