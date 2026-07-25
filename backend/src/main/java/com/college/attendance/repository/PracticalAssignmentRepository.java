package com.college.attendance.repository;

import com.college.attendance.entity.PracticalAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PracticalAssignmentRepository extends JpaRepository<PracticalAssignment, Long> {
    List<PracticalAssignment> findByTeacherIdAndSubjectId(Long teacherId, Long subjectId);
    Optional<PracticalAssignment> findByTeacherIdAndBatchId(Long teacherId, Long batchId);
    List<PracticalAssignment> findByTeacherId(Long teacherId);
}
