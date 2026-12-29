package com.ats.dto.auth;

import com.ats.entity.enums.Role;
import java.time.Instant;

public record UserResponse(
    Long id,
    String fullName,
    String email,
    Role role,
    boolean active,
    Instant createdAt,
    Long candidateId,
    Long recruiterId,
    String companyName
) {}
