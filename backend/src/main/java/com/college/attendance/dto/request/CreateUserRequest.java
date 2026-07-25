package com.college.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public record CreateUserRequest(
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String fullName,
        @Email String email,
        @NotBlank String role   // TEACHER or CLASS_COORDINATOR
) {}
