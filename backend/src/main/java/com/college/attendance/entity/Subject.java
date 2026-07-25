package com.college.attendance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private SubjectType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    public enum SubjectType { TH, PR }

    public Subject() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public SchoolClass getSchoolClass() { return schoolClass; }
    public void setSchoolClass(SchoolClass schoolClass) { this.schoolClass = schoolClass; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public SubjectType getType() { return type; }
    public void setType(SubjectType type) { this.type = type; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Subject s = new Subject();
        public Builder id(Long id) { s.id = id; return this; }
        public Builder schoolClass(SchoolClass v) { s.schoolClass = v; return this; }
        public Builder name(String v) { s.name = v; return this; }
        public Builder type(SubjectType v) { s.type = v; return this; }
        public Builder createdBy(User v) { s.createdBy = v; return this; }
        public Subject build() { return s; }
    }
}
