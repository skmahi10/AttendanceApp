package com.college.attendance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "academic_years")
public class AcademicYear {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "year_label", nullable = false, unique = true, length = 20)
    private String yearLabel;

    @Column(name = "is_current", nullable = false)
    private boolean current = false;

    public AcademicYear() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getYearLabel() { return yearLabel; }
    public void setYearLabel(String yearLabel) { this.yearLabel = yearLabel; }
    public boolean isCurrent() { return current; }
    public void setCurrent(boolean current) { this.current = current; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final AcademicYear a = new AcademicYear();
        public Builder id(Long id) { a.id = id; return this; }
        public Builder yearLabel(String v) { a.yearLabel = v; return this; }
        public Builder current(boolean v) { a.current = v; return this; }
        public AcademicYear build() { return a; }
    }
}
