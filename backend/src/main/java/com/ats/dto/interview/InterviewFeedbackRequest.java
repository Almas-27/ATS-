package com.ats.dto.interview;

import com.ats.entity.enums.Recommendation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record InterviewFeedbackRequest(
    @Min(1) @Max(5) int technicalScore,
    @Min(1) @Max(5) int communicationScore,
    @Min(1) @Max(5) int problemSolvingScore,
    @Min(1) @Max(5) int overallRating,
    String strengths,
    String concerns,
    @NotNull(message = "Recommendation is required")
    Recommendation recommendation,
    String comments
) {}
