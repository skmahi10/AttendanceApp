package com.college.attendance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "subject_assignments")
public class SubjectAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    public SubjectAssignment() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getTeacher() { return teacher; }
    public void setTeacher(User teacher) { this.teacher = teacher; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final SubjectAssignment sa = new SubjectAssignment();
        public Builder id(Long id) { sa.id = id; return this; }
        public Builder teacher(User v) { sa.teacher = v; return this; }
        public Builder subject(Subject v) { sa.subject = v; return this; }
        public SubjectAssignment build() { return sa; }
    }
}
