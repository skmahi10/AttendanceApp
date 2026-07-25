package com.college.attendance.service;

import com.college.attendance.dto.response.ReportRowDto;
import com.college.attendance.entity.*;
import com.college.attendance.exception.ForbiddenAppException;
import com.college.attendance.exception.ResourceNotFoundException;
import com.college.attendance.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final SubjectAssignmentRepository subjectAssignmentRepository;
    private final PracticalAssignmentRepository practicalAssignmentRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;
    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;

    public ReportService(SubjectAssignmentRepository subjectAssignmentRepository,
                          PracticalAssignmentRepository practicalAssignmentRepository,
                          SubjectRepository subjectRepository,
                          StudentRepository studentRepository,
                          AttendanceSessionRepository sessionRepository,
                          AttendanceRecordRepository recordRepository) {
        this.subjectAssignmentRepository = subjectAssignmentRepository;
        this.practicalAssignmentRepository = practicalAssignmentRepository;
        this.subjectRepository = subjectRepository;
        this.studentRepository = studentRepository;
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
    }

    /** Uses the SAME assignment rules as the Attendance module — a teacher can only report on their own assignments. */
    public List<ReportRowDto> generateReport(User teacher, Long classId, Long subjectId, Long batchId,
                                              LocalDate fromDate, LocalDate toDate,
                                              Double minPercent, Double maxPercent) {

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        if (subject.getType() == Subject.SubjectType.TH) {
            subjectAssignmentRepository.findByTeacherIdAndSubjectId(teacher.getId(), subjectId)
                    .orElseThrow(() -> new ForbiddenAppException("Not assigned to this subject"));
        } else {
            if (batchId == null) throw new ForbiddenAppException("Batch required for Practical subject");
            practicalAssignmentRepository.findByTeacherIdAndBatchId(teacher.getId(), batchId)
                    .filter(pa -> pa.getSubject().getId().equals(subjectId))
                    .orElseThrow(() -> new ForbiddenAppException("Not assigned to this batch"));
        }

        List<AttendanceSession> sessions = sessionRepository.findForReport(classId, subjectId, batchId, fromDate, toDate);
        long totalConducted = sessions.size();

        List<Long> sessionIds = sessions.stream().map(AttendanceSession::getId).toList();
        List<AttendanceRecord> records = sessionIds.isEmpty()
                ? List.of()
                : recordRepository.findBySessionIdIn(sessionIds);

        Map<Long, Long> presentCountByStudent = records.stream()
                .filter(r -> r.getStatus() == AttendanceRecord.Status.PRESENT)
                .collect(Collectors.groupingBy(r -> r.getStudent().getId(), Collectors.counting()));

        List<Student> students = batchId != null
                ? studentRepository.findBySchoolClassIdAndActiveTrue(classId) // batch-level filtering can be refined by batchLabel if needed
                : studentRepository.findBySchoolClassIdAndActiveTrue(classId);

        return students.stream()
                .map(s -> {
                    long attended = presentCountByStudent.getOrDefault(s.getId(), 0L);
                    double pct = totalConducted == 0 ? 0.0 : (attended * 100.0 / totalConducted);
                    return new ReportRowDto(
                            s.getId(), s.getRollNumber(), s.getFullName(), subject.getName(),
                            totalConducted, attended, Math.round(pct * 100.0) / 100.0, statusFor(pct)
                    );
                })
                .filter(r -> minPercent == null || r.attendancePercentage() >= minPercent)
                .filter(r -> maxPercent == null || r.attendancePercentage() <= maxPercent)
                .toList();
    }

    private String statusFor(double pct) {
        if (pct >= 85) return "EXCELLENT";
        if (pct >= 75) return "GOOD";
        if (pct >= 65) return "WARNING";
        return "DEFAULTER";
    }
}
