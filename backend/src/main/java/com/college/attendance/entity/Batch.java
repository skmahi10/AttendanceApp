package com.college.attendance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "batches")
public class Batch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(nullable = false, length = 30)
    private String label;

    public Batch() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Batch b = new Batch();
        public Builder id(Long id) { b.id = id; return this; }
        public Builder subject(Subject v) { b.subject = v; return this; }
        public Builder label(String v) { b.label = v; return this; }
        public Batch build() { return b; }
    }
}
