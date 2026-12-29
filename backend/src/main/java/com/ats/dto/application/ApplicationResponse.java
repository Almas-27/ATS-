package com.ats.dto.application;

import com.ats.entity.enums.ApplicationStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ApplicationResponse(
    Long id,
    Long jobId,
    String jobTitle,
    String companyName,
    String jobLocation,
    Long candidateId,
    String candidateName,
    String candidateEmail,
    String candidateHeadline,
    int candidateExperience,
    Long resumeId,
    String resumeFileName,
    ApplicationStatus status,
    BigDecimal matchScore,
    String matchExplanation,
    String coverLetter,
    List<ApplicationStatus> allowedNextStatuses,
    Instant appliedAt,
    Instant updatedAt
) {}
