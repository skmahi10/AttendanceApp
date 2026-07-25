package com.college.attendance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "class_coordinators")
public class ClassCoordinator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false, unique = true)
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public ClassCoordinator() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public SchoolClass getSchoolClass() { return schoolClass; }
    public void setSchoolClass(SchoolClass schoolClass) { this.schoolClass = schoolClass; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ClassCoordinator cc = new ClassCoordinator();
        public Builder id(Long id) { cc.id = id; return this; }
        public Builder schoolClass(SchoolClass v) { cc.schoolClass = v; return this; }
        public Builder user(User v) { cc.user = v; return this; }
        public ClassCoordinator build() { return cc; }
    }
}
