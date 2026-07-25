package com.college.attendance.repository;

import com.college.attendance.entity.ClassCoordinator;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClassCoordinatorRepository extends JpaRepository<ClassCoordinator, Long> {
    Optional<ClassCoordinator> findBySchoolClassId(Long classId);
    boolean existsBySchoolClassId(Long classId);
}
