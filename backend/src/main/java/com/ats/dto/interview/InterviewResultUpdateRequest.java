package com.ats.dto.interview;

import com.ats.entity.enums.InterviewResult;
import jakarta.validation.constraints.NotNull;

public record InterviewResultUpdateRequest(
    @NotNull(message = "Result is required")
    InterviewResult result
) {}
