package com.ats.dto.interview;

import com.ats.entity.enums.Recommendation;
import java.time.Instant;

public record InterviewFeedbackResponse(
    Long id,
    Long interviewId,
    Long reviewerId,
    String reviewerName,
    int technicalScore,
    int communicationScore,
    int problemSolvingScore,
    int overallRating,
    String strengths,
    String concerns,
    Recommendation recommendation,
    String comments,
    Instant submittedAt
) {}
