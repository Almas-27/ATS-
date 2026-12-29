package com.ats.dto.candidate;

import com.ats.entity.enums.ProficiencyLevel;
import jakarta.validation.constraints.NotBlank;

public record CandidateSkillDTO(
    Long skillId,
    @NotBlank(message = "Skill name is required")
    String skillName,
    ProficiencyLevel proficiencyLevel
) {}
