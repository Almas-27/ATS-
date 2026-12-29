package com.ats.dto.candidate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CandidateProfileRequest(
    @Size(max = 30) String phone,
    @Size(max = 120) String location,
    @Size(max = 180) String headline,
    @Min(0) int yearsOfExperience,
    String summary,
    @Size(max = 255) String linkedinUrl,
    @Size(max = 255) String portfolioUrl,
    @Valid List<CandidateSkillDTO> skills
) {}
