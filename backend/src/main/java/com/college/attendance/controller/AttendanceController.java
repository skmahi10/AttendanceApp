package com.college.attendance.controller;

import com.college.attendance.dto.request.MarkAttendanceRequest;
import com.college.attendance.entity.User;
import com.college.attendance.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping
    public ResponseEntity<Void> submit(@AuthenticationPrincipal User teacher,
                                        @Valid @RequestBody MarkAttendanceRequest request) {
        attendanceService.markAttendance(teacher, request);
        return ResponseEntity.ok().build();
    }
}
