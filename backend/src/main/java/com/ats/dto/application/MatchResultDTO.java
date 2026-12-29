package com.ats.dto.application;

import java.math.BigDecimal;
import java.util.List;

public record MatchResultDTO(
    BigDecimal score,
    int matchedWeight,
    int totalWeight,
    List<String> matchedSkills,
    List<String> missingSkills,
    List<String> matchedFromResumeText,
    String explanation
) {}
