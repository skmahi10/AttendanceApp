package com.college.attendance.dto.request;

import jakarta.validation.constraints.NotNull;

// Practical: assign a specific batch of a subject to a teacher
public record AssignBatchRequest(@NotNull Long teacherId, @NotNull Long subjectId, @NotNull Long batchId) {}
