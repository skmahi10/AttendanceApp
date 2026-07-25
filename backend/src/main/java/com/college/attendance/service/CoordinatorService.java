package com.college.attendance.service;

import com.college.attendance.dto.request.*;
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
 * Every method here first confirms the acting user is the coordinator of the
 * class being modified — scoped access, enforced server-side regardless of
 * what the frontend already restricted.
 */
@Service
public class CoordinatorService {

    private final ClassCoordinatorRepository classCoordinatorRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final BatchRepository batchRepository;
    private final UserRepository userRepository;
    private final SubjectAssignmentRepository subjectAssignmentRepository;
    private final PracticalAssignmentRepository practicalAssignmentRepository;

    public CoordinatorService(ClassCoordinatorRepository classCoordinatorRepository,
                              SchoolClassRepository schoolClassRepository,
                              StudentRepository studentRepository,
                              SubjectRepository subjectRepository,
                              BatchRepository batchRepository,
                              UserRepository userRepository,
                              SubjectAssignmentRepository subjectAssignmentRepository,
                              PracticalAssignmentRepository practicalAssignmentRepository) {
        this.classCoordinatorRepository = classCoordinatorRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.batchRepository = batchRepository;
        this.userRepository = userRepository;
        this.subjectAssignmentRepository = subjectAssignmentRepository;
        this.practicalAssignmentRepository = practicalAssignmentRepository;
    }

    private void assertOwnsClass(Long coordinatorUserId, Long classId) {
        ClassCoordinator cc = classCoordinatorRepository.findBySchoolClassId(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class has no coordinator assigned"));
        if (!cc.getUser().getId().equals(coordinatorUserId)) {
            throw new ForbiddenAppException("You are not the coordinator of this class");
        }
    }

    @Transactional
    public Student addStudent(User coordinator, AddStudentRequest req) {
        assertOwnsClass(coordinator.getId(), req.classId());
        SchoolClass sc = schoolClassRepository.findById(req.classId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        Student student = Student.builder()
                .schoolClass(sc)
                .rollNumber(req.rollNumber())
                .fullName(req.fullName())
                .batchLabel(req.batchLabel())
                .active(true)
                .build();
        try {
            return studentRepository.save(student);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictAppException("Roll number already exists in this class");
        }
    }

    public List<Student> listStudents(User coordinator, Long classId) {
        assertOwnsClass(coordinator.getId(), classId);
        return studentRepository.findBySchoolClassIdAndActiveTrue(classId);
    }

    public List<SchoolClass> listMyClasses(User coordinator) {
        return classCoordinatorRepository.findAll().stream()
                .filter(cc -> cc.getUser().getId().equals(coordinator.getId()))
                .map(ClassCoordinator::getSchoolClass)
                .toList();
    }

    public List<com.college.attendance.dto.response.UserDto> listActiveTeachers() {
        return userRepository.findAll().stream()
                .filter(u -> u.isActive() && (u.getRole() == User.UserRole.TEACHER || u.getRole() == User.UserRole.CLASS_COORDINATOR))
                .map(u -> new com.college.attendance.dto.response.UserDto(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getRole().name(), u.isActive()))
                .toList();
    }

    @Transactional
    public Subject createSubject(User coordinator, CreateSubjectRequest req) {
        assertOwnsClass(coordinator.getId(), req.classId());
        SchoolClass sc = schoolClassRepository.findById(req.classId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        Subject.SubjectType type;
        try {
            type = Subject.SubjectType.valueOf(req.type());
        } catch (IllegalArgumentException e) {
            throw new ConflictAppException("Type must be TH or PR");
        }

        Subject subject = Subject.builder()
                .schoolClass(sc)
                .name(req.name())
                .type(type)
                .createdBy(coordinator)
                .build();
        try {
            return subjectRepository.save(subject);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictAppException("Subject already exists for this class");
        }
    }

    public List<Subject> listSubjects(User coordinator, Long classId) {
        assertOwnsClass(coordinator.getId(), classId);
        return subjectRepository.findBySchoolClassId(classId);
    }

    @Transactional
    public void deleteSubject(User coordinator, Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        assertOwnsClass(coordinator.getId(), subject.getSchoolClass().getId());
        if (!subject.getCreatedBy().getId().equals(coordinator.getId())) {
            throw new ForbiddenAppException("Only the creator can delete this subject");
        }
        subjectRepository.delete(subject);
    }

    @Transactional
    public Batch createBatch(User coordinator, CreateBatchRequest req) {
        Subject subject = subjectRepository.findById(req.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        assertOwnsClass(coordinator.getId(), subject.getSchoolClass().getId());
        if (subject.getType() != Subject.SubjectType.PR) {
            throw new ConflictAppException("Batches can only be created for Practical subjects");
        }

        Batch batch = Batch.builder().subject(subject).label(req.label()).build();
        try {
            return batchRepository.save(batch);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictAppException("Batch label already exists for this subject");
        }
    }

    public List<Batch> listBatches(User coordinator, Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        assertOwnsClass(coordinator.getId(), subject.getSchoolClass().getId());
        return batchRepository.findBySubjectId(subjectId);
    }

    // ---------- Faculty assignment ----------

    @Transactional
    public void assignSubjectToTeacher(User coordinator, AssignSubjectRequest req) {
        Subject subject = subjectRepository.findById(req.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        assertOwnsClass(coordinator.getId(), subject.getSchoolClass().getId());
        if (subject.getType() != Subject.SubjectType.TH) {
            throw new ConflictAppException("Use batch assignment for Practical subjects");
        }
        User teacher = userRepository.findById(req.teacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        SubjectAssignment assignment = SubjectAssignment.builder().teacher(teacher).subject(subject).build();
        try {
            subjectAssignmentRepository.save(assignment);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictAppException("Teacher already assigned to this subject");
        }
    }

    @Transactional
    public void assignBatchToTeacher(User coordinator, AssignBatchRequest req) {
        Subject subject = subjectRepository.findById(req.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        assertOwnsClass(coordinator.getId(), subject.getSchoolClass().getId());
        if (subject.getType() != Subject.SubjectType.PR) {
            throw new ConflictAppException("Batch assignment only applies to Practical subjects");
        }
        Batch batch = batchRepository.findById(req.batchId())
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
        if (!batch.getSubject().getId().equals(subject.getId())) {
            throw new ConflictAppException("Batch does not belong to this subject");
        }
        User teacher = userRepository.findById(req.teacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        PracticalAssignment assignment = PracticalAssignment.builder()
                .teacher(teacher).subject(subject).batch(batch).build();
        try {
            practicalAssignmentRepository.save(assignment);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictAppException("Teacher already assigned to this batch");
        }
    }
}
