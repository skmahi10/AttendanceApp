package com.college.attendance.dto.response;

public record UserDto(Long id, String username, String fullName, String email, String role, boolean active) {}
