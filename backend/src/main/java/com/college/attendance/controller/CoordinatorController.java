package com.college.attendance.controller;

import com.college.attendance.dto.request.*;
import com.college.attendance.entity.*;
import com.college.attendance.service.CoordinatorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coordinator")
public class CoordinatorController {

    private final CoordinatorService coordinatorService;

    public CoordinatorController(CoordinatorService coordinatorService) {
        this.coordinatorService = coordinatorService;
    }

    @GetMapping("/my-classes")
    public List<SchoolClass> myClasses(@AuthenticationPrincipal User coordinator) {
        return coordinatorService.listMyClasses(coordinator);
    }

    @GetMapping("/teachers")
    public List<com.college.attendance.dto.response.UserDto> listTeachers() {
        return coordinatorService.listActiveTeachers();
    }

    @PostMapping("/students")
    public Student addStudent(@AuthenticationPrincipal User coordinator, @Valid @RequestBody AddStudentRequest req) {
        return coordinatorService.addStudent(coordinator, req);
    }

    @GetMapping("/classes/{classId}/students")
    public List<Student> listStudents(@AuthenticationPrincipal User coordinator, @PathVariable Long classId) {
        return coordinatorService.listStudents(coordinator, classId);
    }

    @PostMapping("/subjects")
    public Subject createSubject(@AuthenticationPrincipal User coordinator, @Valid @RequestBody CreateSubjectRequest req) {
        return coordinatorService.createSubject(coordinator, req);
    }

    @GetMapping("/classes/{classId}/subjects")
    public List<Subject> listSubjects(@AuthenticationPrincipal User coordinator, @PathVariable Long classId) {
        return coordinatorService.listSubjects(coordinator, classId);
    }

    @DeleteMapping("/subjects/{subjectId}")
    public ResponseEntity<Void> deleteSubject(@AuthenticationPrincipal User coordinator, @PathVariable Long subjectId) {
        coordinatorService.deleteSubject(coordinator, subjectId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/batches")
    public Batch createBatch(@AuthenticationPrincipal User coordinator, @Valid @RequestBody CreateBatchRequest req) {
        return coordinatorService.createBatch(coordinator, req);
    }

    @GetMapping("/subjects/{subjectId}/batches")
    public List<Batch> listBatches(@AuthenticationPrincipal User coordinator, @PathVariable Long subjectId) {
        return coordinatorService.listBatches(coordinator, subjectId);
    }

    @PostMapping("/assign-subject")
    public ResponseEntity<Void> assignSubject(@AuthenticationPrincipal User coordinator, @Valid @RequestBody AssignSubjectRequest req) {
        coordinatorService.assignSubjectToTeacher(coordinator, req);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/assign-batch")
    public ResponseEntity<Void> assignBatch(@AuthenticationPrincipal User coordinator, @Valid @RequestBody AssignBatchRequest req) {
        coordinatorService.assignBatchToTeacher(coordinator, req);
        return ResponseEntity.ok().build();
    }
}
