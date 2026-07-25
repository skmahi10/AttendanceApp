package com.college.attendance.service;

import com.college.attendance.entity.Student;
import com.college.attendance.entity.Subject;
import com.college.attendance.entity.User;
import com.college.attendance.exception.ForbiddenAppException;
import com.college.attendance.exception.ResourceNotFoundException;
import com.college.attendance.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentLookupService {

    private final SubjectRepository subjectRepository;
    private final SubjectAssignmentRepository subjectAssignmentRepository;
    private final PracticalAssignmentRepository practicalAssignmentRepository;
    private final StudentRepository studentRepository;
    private final BatchRepository batchRepository;

    public StudentLookupService(SubjectRepository subjectRepository,
                                 SubjectAssignmentRepository subjectAssignmentRepository,
                                 PracticalAssignmentRepository practicalAssignmentRepository,
                                 StudentRepository studentRepository,
                                 BatchRepository batchRepository) {
        this.subjectRepository = subjectRepository;
        this.subjectAssignmentRepository = subjectAssignmentRepository;
        this.practicalAssignmentRepository = practicalAssignmentRepository;
        this.studentRepository = studentRepository;
        this.batchRepository = batchRepository;
    }

    public List<Student> getStudentsForSession(User teacher, Long classId, Long subjectId, Long batchId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        if (!subject.getSchoolClass().getId().equals(classId)) {
            throw new ForbiddenAppException("Subject does not belong to this class");
        }

        if (subject.getType() == Subject.SubjectType.TH) {
            subjectAssignmentRepository.findByTeacherIdAndSubjectId(teacher.getId(), subjectId)
                    .orElseThrow(() -> new ForbiddenAppException("Not assigned to this subject"));
            return studentRepository.findBySchoolClassIdAndActiveTrue(classId);
        } else {
            if (batchId == null) throw new ForbiddenAppException("Batch is required for Practical subjects");
            practicalAssignmentRepository.findByTeacherIdAndBatchId(teacher.getId(), batchId)
                    .filter(pa -> pa.getSubject().getId().equals(subjectId))
                    .orElseThrow(() -> new ForbiddenAppException("Not assigned to this batch"));

            var batch = batchRepository.findById(batchId)
                    .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
            return studentRepository.findBySchoolClassIdAndBatchLabelAndActiveTrue(classId, batch.getLabel());
        }
    }
}
