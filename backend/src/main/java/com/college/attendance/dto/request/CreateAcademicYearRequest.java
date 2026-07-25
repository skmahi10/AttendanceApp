package com.college.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateAcademicYearRequest(@NotBlank String yearLabel) {}
