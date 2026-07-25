package com.college.attendance.controller;

import com.college.attendance.dto.response.BatchDto;
import com.college.attendance.dto.response.ClassDto;
import com.college.attendance.dto.response.SubjectDto;
import com.college.attendance.entity.Student;
import com.college.attendance.entity.User;
import com.college.attendance.service.AssignmentFilterService;
import com.college.attendance.service.StudentLookupService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final AssignmentFilterService filterService;
    private final StudentLookupService studentLookupService;

    public TeacherController(AssignmentFilterService filterService, StudentLookupService studentLookupService) {
        this.filterService = filterService;
        this.studentLookupService = studentLookupService;
    }

    @GetMapping("/classes")
    public List<ClassDto> myClasses(@AuthenticationPrincipal User teacher) {
        return filterService.getAssignedClasses(teacher.getId());
    }

    @GetMapping("/classes/{classId}/subjects")
    public List<SubjectDto> mySubjects(@AuthenticationPrincipal User teacher, @PathVariable Long classId) {
        return filterService.getAssignedSubjects(teacher.getId(), classId);
    }

    @GetMapping("/subjects/{subjectId}/batches")
    public List<BatchDto> myBatches(@AuthenticationPrincipal User teacher, @PathVariable Long subjectId) {
        return filterService.getAssignedBatches(teacher.getId(), subjectId);
    }

    // Students shown only after class/subject/batch is a validated assignment of this teacher
    @GetMapping("/classes/{classId}/subjects/{subjectId}/students")
    public List<Student> studentsForAttendance(@AuthenticationPrincipal User teacher,
                                                @PathVariable Long classId,
                                                @PathVariable Long subjectId,
                                                @RequestParam(required = false) Long batchId) {
        return studentLookupService.getStudentsForSession(teacher, classId, subjectId, batchId);
    }
}
