package com.college.attendance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "practical_assignments")
public class PracticalAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    private Batch batch;

    public PracticalAssignment() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getTeacher() { return teacher; }
    public void setTeacher(User teacher) { this.teacher = teacher; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public Batch getBatch() { return batch; }
    public void setBatch(Batch batch) { this.batch = batch; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final PracticalAssignment pa = new PracticalAssignment();
        public Builder id(Long id) { pa.id = id; return this; }
        public Builder teacher(User v) { pa.teacher = v; return this; }
        public Builder subject(Subject v) { pa.subject = v; return this; }
        public Builder batch(Batch v) { pa.batch = v; return this; }
        public PracticalAssignment build() { return pa; }
    }
}
