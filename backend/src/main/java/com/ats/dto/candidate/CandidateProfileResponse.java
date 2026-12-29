package com.ats.dto.candidate;

import com.ats.dto.resume.ResumeResponse;
import java.time.Instant;
import java.util.List;

public record CandidateProfileResponse(
    Long id,
    Long userId,
    String fullName,
    String email,
    String phone,
    String location,
    String headline,
    int yearsOfExperience,
    String summary,
    String linkedinUrl,
    String portfolioUrl,
    List<CandidateSkillDTO> skills,
    ResumeResponse activeResume,
    Instant updatedAt
) {}
