CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE,
    role ENUM('ADMIN','CLASS_COORDINATOR','TEACHER') NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE academic_years (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    year_label VARCHAR(20) NOT NULL UNIQUE,     -- e.g. 2025-2026
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE classes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    academic_year_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,                  -- e.g. SE-A
    CONSTRAINT fk_class_year FOREIGN KEY (academic_year_id) REFERENCES academic_years(id),
    UNIQUE KEY uq_class_year_name (academic_year_id, name)
) ENGINE=InnoDB;

CREATE TABLE class_coordinators (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_id BIGINT NOT NULL UNIQUE,            -- one coordinator per class, enforced
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_cc_class FOREIGN KEY (class_id) REFERENCES classes(id),
    CONSTRAINT fk_cc_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_id BIGINT NOT NULL,
    batch_label VARCHAR(30),                    -- e.g. B1 (student's own batch group)
    roll_number VARCHAR(30) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES classes(id),
    UNIQUE KEY uq_roll_per_class (class_id, roll_number)
) ENGINE=InnoDB;

CREATE TABLE subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    type ENUM('TH','PR') NOT NULL,
    created_by BIGINT NOT NULL,
    CONSTRAINT fk_subject_class FOREIGN KEY (class_id) REFERENCES classes(id),
    CONSTRAINT fk_subject_creator FOREIGN KEY (created_by) REFERENCES users(id),
    UNIQUE KEY uq_subject_per_class (class_id, name)
) ENGINE=InnoDB;

CREATE TABLE batches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_id BIGINT NOT NULL,                 -- only for PR-type subjects
    label VARCHAR(30) NOT NULL,                 -- e.g. B1, B2
    CONSTRAINT fk_batch_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    UNIQUE KEY uq_batch_per_subject (subject_id, label)
) ENGINE=InnoDB;

CREATE TABLE subject_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,                 -- Theory assignment = entire class
    CONSTRAINT fk_sa_teacher FOREIGN KEY (teacher_id) REFERENCES users(id),
    CONSTRAINT fk_sa_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    UNIQUE KEY uq_teacher_subject (teacher_id, subject_id)
) ENGINE=InnoDB;

CREATE TABLE practical_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    batch_id BIGINT NOT NULL,
    CONSTRAINT fk_pa_teacher FOREIGN KEY (teacher_id) REFERENCES users(id),
    CONSTRAINT fk_pa_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_pa_batch FOREIGN KEY (batch_id) REFERENCES batches(id),
    UNIQUE KEY uq_teacher_batch (teacher_id, batch_id)
) ENGINE=InnoDB;

CREATE TABLE attendance_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    batch_id BIGINT NULL,                       -- NULL = entire class (Theory)
    session_date DATE NOT NULL,
    slot_number INT NOT NULL,
    locked_by BIGINT NOT NULL,
    locked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_as_class FOREIGN KEY (class_id) REFERENCES classes(id),
    CONSTRAINT fk_as_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_as_batch FOREIGN KEY (batch_id) REFERENCES batches(id),
    CONSTRAINT fk_as_teacher FOREIGN KEY (locked_by) REFERENCES users(id),
    UNIQUE KEY uq_session_slot (class_id, subject_id, batch_id, session_date, slot_number)
) ENGINE=InnoDB;

CREATE TABLE attendance_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    status ENUM('PRESENT','ABSENT') NOT NULL,
    CONSTRAINT fk_ar_session FOREIGN KEY (session_id) REFERENCES attendance_sessions(id),
    CONSTRAINT fk_ar_student FOREIGN KEY (student_id) REFERENCES students(id),
    UNIQUE KEY uq_record_per_student (session_id, student_id)
) ENGINE=InnoDB;

CREATE INDEX idx_students_class ON students(class_id);
CREATE INDEX idx_subjects_class ON subjects(class_id);
CREATE INDEX idx_sessions_date ON attendance_sessions(session_date);
