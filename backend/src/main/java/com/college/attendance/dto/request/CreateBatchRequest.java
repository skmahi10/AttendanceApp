package com.college.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateBatchRequest(@NotNull Long subjectId, @NotBlank String label) {}
