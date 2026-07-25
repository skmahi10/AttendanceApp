package com.college.attendance.repository;

import com.college.attendance.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BatchRepository extends JpaRepository<Batch, Long> {
    List<Batch> findBySubjectId(Long subjectId);
}
