package com.college.attendance.dto.request;

import jakarta.validation.constraints.NotNull;

public record AssignCoordinatorRequest(@NotNull Long classId, @NotNull Long userId) {}
