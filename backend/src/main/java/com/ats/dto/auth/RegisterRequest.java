package com.ats.dto.auth;

import com.ats.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 120)
    String fullName,

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 180)
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
    String password,

    @NotNull(message = "Role is required")
    Role role,

    // Optional fields when registering as RECRUITER
    String companyName,
    String department,
    String designation,

    // Optional fields when registering as CANDIDATE
    String phone,
    String location
) {}
