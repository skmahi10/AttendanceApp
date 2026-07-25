package com.college.attendance.repository;

import com.college.attendance.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    Optional<AttendanceSession> findBySchoolClassIdAndSubjectIdAndBatchIdAndSessionDateAndSlotNumber(
            Long classId, Long subjectId, Long batchId, LocalDate sessionDate, Integer slotNumber);

    @Query("SELECT s FROM AttendanceSession s WHERE s.schoolClass.id = :classId AND s.subject.id = :subjectId " +
           "AND (:batchId IS NULL OR s.batch.id = :batchId) AND s.sessionDate BETWEEN :fromDate AND :toDate")
    List<AttendanceSession> findForReport(@Param("classId") Long classId,
                                           @Param("subjectId") Long subjectId,
                                           @Param("batchId") Long batchId,
                                           @Param("fromDate") LocalDate fromDate,
                                           @Param("toDate") LocalDate toDate);
}
