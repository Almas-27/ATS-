package com.ats.dto.job;

public record JobSkillResponse(
    Long skillId,
    String skillName,
    boolean required,
    int weight
) {}
