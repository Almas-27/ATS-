package com.ats.dto.application;

import jakarta.validation.constraints.NotNull;

public record ApplicationCreateRequest(
    @NotNull(message = "Job ID is required")
    Long jobId,
    Long resumeId,
    String coverLetter
) {}
