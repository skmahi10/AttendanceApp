package com.college.attendance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "attendance_records")
public class AttendanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private AttendanceSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Status status;

    public enum Status { PRESENT, ABSENT }

    public AttendanceRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public AttendanceSession getSession() { return session; }
    public void setSession(AttendanceSession session) { this.session = session; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final AttendanceRecord r = new AttendanceRecord();
        public Builder id(Long id) { r.id = id; return this; }
        public Builder session(AttendanceSession v) { r.session = v; return this; }
        public Builder student(Student v) { r.student = v; return this; }
        public Builder status(Status v) { r.status = v; return this; }
        public AttendanceRecord build() { return r; }
    }
}
