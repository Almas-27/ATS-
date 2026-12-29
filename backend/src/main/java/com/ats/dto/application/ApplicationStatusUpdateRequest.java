package com.ats.dto.application;

import com.ats.entity.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record ApplicationStatusUpdateRequest(
    @NotNull(message = "Target status is required")
    ApplicationStatus status,
    String remarks
) {}
