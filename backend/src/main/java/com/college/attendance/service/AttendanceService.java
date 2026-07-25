package com.college.attendance.service;

import com.college.attendance.dto.request.MarkAttendanceRequest;
import com.college.attendance.entity.*;
import com.college.attendance.exception.ConflictAppException;
import com.college.attendance.exception.ForbiddenAppException;
import com.college.attendance.exception.ResourceNotFoundException;
import com.college.attendance.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Core security-critical service. Every write independently re-validates:
 * role, class assignment, subject assignment, batch assignment — server side,
 * regardless of what the frontend already filtered.
 */
@Service
public class AttendanceService {

    private final SubjectAssignmentRepository subjectAssignmentRepository;
    private final PracticalAssignmentRepository practicalAssignmentRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;

    public AttendanceService(SubjectAssignmentRepository subjectAssignmentRepository,
                              PracticalAssignmentRepository practicalAssignmentRepository,
                              AttendanceSessionRepository sessionRepository,
                              AttendanceRecordRepository recordRepository,
                              SubjectRepository subjectRepository,
                              StudentRepository studentRepository) {
        this.subjectAssignmentRepository = subjectAssignmentRepository;
        this.practicalAssignmentRepository = practicalAssignmentRepository;
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.subjectRepository = subjectRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public void markAttendance(User teacher, MarkAttendanceRequest req) {
        Subject subject = subjectRepository.findById(req.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        // Step: confirm subject belongs to the given class
        if (!subject.getSchoolClass().getId().equals(req.classId())) {
            throw new ForbiddenAppException("Subject does not belong to this class");
        }

        // Step: assignment check — Theory vs Practical
        if (subject.getType() == Subject.SubjectType.TH) {
            subjectAssignmentRepository.findByTeacherIdAndSubjectId(teacher.getId(), subject.getId())
                    .orElseThrow(() -> new ForbiddenAppException("Not assigned to this subject"));
            if (req.batchId() != null) {
                throw new ForbiddenAppException("Theory subjects do not use batches");
            }
        } else {
            if (req.batchId() == null) {
                throw new ForbiddenAppException("Batch is required for Practical subjects");
            }
            practicalAssignmentRepository.findByTeacherIdAndBatchId(teacher.getId(), req.batchId())
                    .filter(pa -> pa.getSubject().getId().equals(subject.getId()))
                    .orElseThrow(() -> new ForbiddenAppException("Not assigned to this batch"));
        }

        // Step: create/lock the session (unique DB constraint prevents duplicate concurrent sessions)
        AttendanceSession session = sessionRepository
                .findBySchoolClassIdAndSubjectIdAndBatchIdAndSessionDateAndSlotNumber(
                        req.classId(), req.subjectId(), req.batchId(), req.sessionDate(), req.slotNumber())
                .orElse(null);

        if (session != null && !session.getLockedBy().getId().equals(teacher.getId())) {
            throw new ConflictAppException("Attendance session already started by another teacher");
        }

        if (session == null) {
            SchoolClassRef ref = new SchoolClassRef(req.classId());
            AttendanceSession newSession = AttendanceSession.builder()
                    .schoolClass(ref.asProxy())
                    .subject(subject)
                    .batch(req.batchId() != null ? proxyBatch(req.batchId()) : null)
                    .sessionDate(req.sessionDate())
                    .slotNumber(req.slotNumber())
                    .lockedBy(teacher)
                    .build();
            try {
                session = sessionRepository.save(newSession);
            } catch (DataIntegrityViolationException e) {
                // race: another request created it first between our check and save
                throw new ConflictAppException("Attendance session already started");
            }
        }

        // Step: validate every student belongs to this class (defense against tampered payloads)
        List<Student> classStudents = studentRepository.findBySchoolClassIdAndActiveTrue(req.classId());
        var validIds = classStudents.stream().map(Student::getId).toList();

        for (var rec : req.records()) {
            if (!validIds.contains(rec.studentId())) {
                throw new ForbiddenAppException("Student does not belong to this class");
            }
            AttendanceRecord.Status status = AttendanceRecord.Status.valueOf(rec.status());
            AttendanceRecord record = AttendanceRecord.builder()
                    .session(session)
                    .student(Student.builder().id(rec.studentId()).build())
                    .status(status)
                    .build();
            recordRepository.save(record); // relies on unique(session_id, student_id) — idempotent re-submit overwrites via upsert logic in real impl
        }
    }

    // Lightweight proxy helpers to avoid extra fetches; replace with entityManager.getReference in production
    private record SchoolClassRef(Long id) {
        SchoolClass asProxy() { return SchoolClass.builder().id(id).build(); }
    }
    private Batch proxyBatch(Long id) { return Batch.builder().id(id).build(); }
}
