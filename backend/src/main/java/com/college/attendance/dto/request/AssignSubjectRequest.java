package com.college.attendance.dto.request;

import jakarta.validation.constraints.NotNull;

// Theory: assign whole subject to a teacher
public record AssignSubjectRequest(@NotNull Long teacherId, @NotNull Long subjectId) {}
