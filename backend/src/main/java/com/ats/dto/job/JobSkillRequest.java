package com.ats.dto.job;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record JobSkillRequest(
    @NotBlank(message = "Skill name is required")
    String skillName,
    boolean required,
    @Min(1) @Max(5)
    int weight
) {}
