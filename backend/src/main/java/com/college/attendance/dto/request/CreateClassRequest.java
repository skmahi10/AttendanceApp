package com.college.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateClassRequest(@NotNull Long academicYearId, @NotBlank String name) {}
