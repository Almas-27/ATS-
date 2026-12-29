package com.ats.dto.interview;

import com.ats.entity.enums.InterviewMode;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record InterviewCreateRequest(
    @NotNull(message = "Application ID is required")
    Long applicationId,

    @NotBlank(message = "Round name is required")
    String roundName,

    @NotNull(message = "Interview date and time is required")
    @Future(message = "Interview must be scheduled in the future")
    LocalDateTime scheduledAt,

    @Min(15)
    int durationMinutes,

    @NotNull(message = "Interview mode is required")
    InterviewMode mode,

    String meetingLink,
    String location,

    @NotBlank(message = "Interviewer name is required")
    String interviewerName,

    @NotBlank(message = "Interviewer email is required")
    @Email(message = "Valid interviewer email is required")
    String interviewerEmail
) {}
