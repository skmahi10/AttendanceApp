package com.college.attendance.dto.response;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        Long userId,
        String username,
        String fullName,
        String role
) {}
