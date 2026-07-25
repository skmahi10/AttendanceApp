package com.college.attendance.controller;

import com.college.attendance.dto.request.*;
import com.college.attendance.dto.response.*;
import com.college.attendance.entity.SchoolClass;
import com.college.attendance.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Users (Teachers / Coordinators)
    @PostMapping("/users")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody CreateUserRequest req) {
        return ResponseEntity.ok(adminService.createUser(req));
    }

    @GetMapping("/users")
    public List<UserDto> listUsers() {
        return adminService.listUsers();
    }

    @PatchMapping("/users/{userId}/active")
    public UserDto setActive(@PathVariable Long userId, @Valid @RequestBody ToggleActiveRequest req) {
        return adminService.setActive(userId, req.active());
    }

    @PatchMapping("/users/{userId}/reset-password")
    public ResponseEntity<Void> resetPassword(@PathVariable Long userId, @Valid @RequestBody ResetPasswordRequest req) {
        adminService.resetPassword(userId, req.newPassword());
        return ResponseEntity.ok().build();
    }

    // Academic Years
    @PostMapping("/academic-years")
    public AcademicYearDto createYear(@Valid @RequestBody CreateAcademicYearRequest req) {
        return adminService.createAcademicYear(req);
    }

    @GetMapping("/academic-years")
    public List<AcademicYearDto> listYears() {
        return adminService.listAcademicYears();
    }

    @PatchMapping("/academic-years/{yearId}/set-current")
    public AcademicYearDto setCurrentYear(@PathVariable Long yearId) {
        return adminService.setCurrentAcademicYear(yearId);
    }

    // Classes
    @PostMapping("/classes")
    public SchoolClass createClass(@Valid @RequestBody CreateClassRequest req) {
        return adminService.createClass(req);
    }

    @GetMapping("/classes")
    public List<SchoolClass> listClasses(@RequestParam Long academicYearId) {
        return adminService.listClasses(academicYearId);
    }

    // Coordinator assignment
    @PostMapping("/class-coordinators")
    public ResponseEntity<Void> assignCoordinator(@Valid @RequestBody AssignCoordinatorRequest req) {
        adminService.assignCoordinator(req);
        return ResponseEntity.ok().build();
    }
}
