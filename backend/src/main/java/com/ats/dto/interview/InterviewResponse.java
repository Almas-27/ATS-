package com.ats.dto.interview;

import com.ats.entity.enums.InterviewMode;
import com.ats.entity.enums.InterviewResult;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

public record InterviewResponse(
    Long id,
    Long applicationId,
    Long jobId,
    String jobTitle,
    String companyName,
    Long candidateId,
    String candidateName,
    String candidateEmail,
    String roundName,
    LocalDateTime scheduledAt,
    int durationMinutes,
    InterviewMode mode,
    String meetingLink,
    String location,
    String interviewerName,
    String interviewerEmail,
    InterviewResult result,
    String scheduledByName,
    List<InterviewFeedbackResponse> feedback,
    Instant createdAt
) {}
