package com.college.attendance.service;

import com.college.attendance.dto.request.*;
import com.college.attendance.dto.response.*;
import com.college.attendance.entity.*;
import com.college.attendance.exception.ConflictAppException;
import com.college.attendance.exception.ResourceNotFoundException;
import com.college.attendance.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AcademicYearRepository academicYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final ClassCoordinatorRepository classCoordinatorRepository;

    public AdminService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                         AcademicYearRepository academicYearRepository,
                         SchoolClassRepository schoolClassRepository,
                         ClassCoordinatorRepository classCoordinatorRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.academicYearRepository = academicYearRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.classCoordinatorRepository = classCoordinatorRepository;
    }

    @Transactional
    public UserDto createUser(CreateUserRequest req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new ConflictAppException("Username already taken");
        }
        User.UserRole role;
        try {
            role = User.UserRole.valueOf(req.role());
        } catch (IllegalArgumentException e) {
            throw new ConflictAppException("Invalid role");
        }
        if (role == User.UserRole.ADMIN) {
            throw new ConflictAppException("Cannot create another Admin via this endpoint");
        }

        User user = User.builder()
                .username(req.username())
                .passwordHash(passwordEncoder.encode(req.password()))
                .fullName(req.fullName())
                .email(req.email())
                .role(role)
                .active(true)
                .build();
        User saved = userRepository.save(user);
        return toDto(saved);
    }

    public List<UserDto> listUsers() {
        return userRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public UserDto setActive(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(active);
        return toDto(userRepository.save(user));
    }

    @Transactional
    public void resetPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional
    public AcademicYearDto createAcademicYear(CreateAcademicYearRequest req) {
        AcademicYear year = AcademicYear.builder().yearLabel(req.yearLabel()).current(false).build();
        try {
            AcademicYear saved = academicYearRepository.save(year);
            return new AcademicYearDto(saved.getId(), saved.getYearLabel(), saved.isCurrent());
        } catch (DataIntegrityViolationException e) {
            throw new ConflictAppException("Academic year already exists");
        }
    }

    @Transactional
    public AcademicYearDto setCurrentAcademicYear(Long yearId) {
        academicYearRepository.findByCurrentTrue().ifPresent(y -> {
            y.setCurrent(false);
            academicYearRepository.save(y);
        });
        AcademicYear year = academicYearRepository.findById(yearId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found"));
        year.setCurrent(true);
        AcademicYear saved = academicYearRepository.save(year);
        return new AcademicYearDto(saved.getId(), saved.getYearLabel(), saved.isCurrent());
    }

    public List<AcademicYearDto> listAcademicYears() {
        return academicYearRepository.findAll().stream()
                .map(y -> new AcademicYearDto(y.getId(), y.getYearLabel(), y.isCurrent()))
                .toList();
    }

    @Transactional
    public SchoolClassDto createClass(CreateClassRequest req) {
        AcademicYear year = academicYearRepository.findById(req.academicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found"));
        SchoolClass sc = SchoolClass.builder().academicYear(year).name(req.name()).build();
        try {
            SchoolClass saved = schoolClassRepository.save(sc);
            return toClassDto(saved);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictAppException("Class already exists for this academic year");
        }
    }

    public List<SchoolClassDto> listClasses(Long academicYearId) {
        return schoolClassRepository.findByAcademicYearId(academicYearId).stream()
                .map(this::toClassDto)
                .toList();
    }

    private SchoolClassDto toClassDto(SchoolClass sc) {
        return new SchoolClassDto(sc.getId(), sc.getName(), sc.getAcademicYear().getId());
    }

    @Transactional
    public void assignCoordinator(AssignCoordinatorRequest req) {
        if (classCoordinatorRepository.existsBySchoolClassId(req.classId())) {
            throw new ConflictAppException("This class already has a coordinator assigned");
        }
        User user = userRepository.findById(req.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != User.UserRole.CLASS_COORDINATOR) {
            throw new ConflictAppException("User is not a Class Coordinator");
        }
        SchoolClass sc = schoolClassRepository.findById(req.classId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        ClassCoordinator cc = ClassCoordinator.builder().schoolClass(sc).user(user).build();
        try {
            classCoordinatorRepository.save(cc);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictAppException("This class already has a coordinator assigned");
        }
    }

    private UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getRole().name(), u.isActive());
    }
}