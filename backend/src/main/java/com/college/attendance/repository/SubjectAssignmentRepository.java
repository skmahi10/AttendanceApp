package com.college.attendance.repository;

import com.college.attendance.entity.SubjectAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SubjectAssignmentRepository extends JpaRepository<SubjectAssignment, Long> {
    List<SubjectAssignment> findByTeacherIdAndSubjectSchoolClassId(Long teacherId, Long classId);
    Optional<SubjectAssignment> findByTeacherIdAndSubjectId(Long teacherId, Long subjectId);
    List<SubjectAssignment> findByTeacherId(Long teacherId);
}
