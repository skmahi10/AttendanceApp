package com.college.attendance.dto.request;

import jakarta.validation.constraints.NotNull;

public record ToggleActiveRequest(@NotNull Boolean active) {}
