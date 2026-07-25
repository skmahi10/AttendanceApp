package com.college.attendance.service;

import com.college.attendance.dto.response.BatchDto;
import com.college.attendance.dto.response.ClassDto;
import com.college.attendance.dto.response.SubjectDto;
import com.college.attendance.entity.Subject;
import com.college.attendance.repository.PracticalAssignmentRepository;
import com.college.attendance.repository.SubjectAssignmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * SINGLE shared source of truth for "what can this teacher see" —
 * used identically by both the Attendance page and the Reports page.
 * Never duplicate this filtering logic elsewhere.
 */
@Service
public class AssignmentFilterService {

    private final SubjectAssignmentRepository subjectAssignmentRepository;
    private final PracticalAssignmentRepository practicalAssignmentRepository;

    public AssignmentFilterService(SubjectAssignmentRepository subjectAssignmentRepository,
                                    PracticalAssignmentRepository practicalAssignmentRepository) {
        this.subjectAssignmentRepository = subjectAssignmentRepository;
        this.practicalAssignmentRepository = practicalAssignmentRepository;
    }

    /** All classes this teacher has ANY assignment in (theory or practical). */
    public List<ClassDto> getAssignedClasses(Long teacherId) {
        var theoryClasses = subjectAssignmentRepository.findByTeacherId(teacherId).stream()
                .map(sa -> sa.getSubject().getSchoolClass());
        var practicalClasses = practicalAssignmentRepository.findByTeacherId(teacherId).stream()
                .map(pa -> pa.getSubject().getSchoolClass());

        return Stream.concat(theoryClasses, practicalClasses)
                .distinct()
                .map(c -> new ClassDto(c.getId(), c.getName()))
                .collect(Collectors.toList());
    }

    /** Subjects assigned to this teacher, scoped to one class only. */
    public List<SubjectDto> getAssignedSubjects(Long teacherId, Long classId) {
        var theory = subjectAssignmentRepository.findByTeacherIdAndSubjectSchoolClassId(teacherId, classId).stream()
                .map(sa -> subjectToDto(sa.getSubject()));
        var practical = practicalAssignmentRepository.findByTeacherId(teacherId).stream()
                .map(pa -> pa.getSubject())
                .filter(s -> s.getSchoolClass().getId().equals(classId))
                .map(this::subjectToDto);

        return Stream.concat(theory, practical).distinct().collect(Collectors.toList());
    }

    /** Batches assigned to this teacher, scoped to one subject only. */
    public List<BatchDto> getAssignedBatches(Long teacherId, Long subjectId) {
        return practicalAssignmentRepository.findByTeacherIdAndSubjectId(teacherId, subjectId).stream()
                .map(pa -> new BatchDto(pa.getBatch().getId(), pa.getBatch().getLabel()))
                .distinct()
                .collect(Collectors.toList());
    }

    private SubjectDto subjectToDto(Subject s) {
        return new SubjectDto(s.getId(), s.getName(), s.getType().name());
    }
}
