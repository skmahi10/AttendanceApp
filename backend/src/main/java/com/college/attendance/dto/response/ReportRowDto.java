package com.college.attendance.dto.response;

public record ReportRowDto(
        Long studentId,
        String rollNumber,
        String studentName,
        String subject,
        long classesConducted,
        long classesAttended,
        double attendancePercentage,
        String status  // EXCELLENT / GOOD / WARNING / DEFAULTER
) {}
