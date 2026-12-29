package com.ats.dto.application;

import com.ats.entity.enums.ApplicationStatus;
import java.time.Instant;

public record ApplicationHistoryResponse(
    Long id,
    ApplicationStatus fromStatus,
    ApplicationStatus toStatus,
    String changedByName,
    String changedByRole,
    String remarks,
    Instant changedAt
) {}
