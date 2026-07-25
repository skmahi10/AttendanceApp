package com.college.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddStudentRequest(
        @NotNull Long classId,
        @NotBlank String rollNumber,
        @NotBlank String fullName,
        String batchLabel
) {}
