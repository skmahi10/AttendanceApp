package com.college.attendance.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record MarkAttendanceRequest(
        @NotNull Long classId,
        @NotNull Long subjectId,
        Long batchId,               // null for Theory (entire class)
        @NotNull LocalDate sessionDate,
        @NotNull Integer slotNumber,
        @NotEmpty List<@Valid StudentStatus> records
) {
    public record StudentStatus(@NotNull Long studentId, @NotNull String status) {}
}
