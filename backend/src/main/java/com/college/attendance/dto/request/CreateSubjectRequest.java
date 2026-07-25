package com.college.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateSubjectRequest(
        @NotNull Long classId,
        @NotBlank String name,
        @NotBlank String type   // TH or PR
) {}
