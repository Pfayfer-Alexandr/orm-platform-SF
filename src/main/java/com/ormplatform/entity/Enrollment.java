package com.ormplatform.entity;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "enrollments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "course_id"}))
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "enroll_date")
    private LocalDateTime enrollDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EnrollmentStatus status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public LocalDateTime getEnrollDate() { return enrollDate; }
    public void setEnrollDate(LocalDateTime enrollDate) { this.enrollDate = enrollDate; }
    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Enrollment)) return false;
        Enrollment that = (Enrollment) o;
        return id != null && java.util.Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Enrollment{id=" + id + ", status=" + status + "}";
    }

    public Enrollment() {}
    public Enrollment(Long id, User student, Course course, LocalDateTime enrollDate, EnrollmentStatus status) {
        this.id = id; this.student = student; this.course = course;
        this.enrollDate = enrollDate; this.status = status;
    }

    public static class EnrollmentBuilder {
        private Long id;
        private User student;
        private Course course;
        private LocalDateTime enrollDate;
        private EnrollmentStatus status;
        public EnrollmentBuilder id(Long id) { this.id = id; return this; }
        public EnrollmentBuilder student(User student) { this.student = student; return this; }
        public EnrollmentBuilder course(Course course) { this.course = course; return this; }
        public EnrollmentBuilder enrollDate(LocalDateTime enrollDate) { this.enrollDate = enrollDate; return this; }
        public EnrollmentBuilder status(EnrollmentStatus status) { this.status = status; return this; }
        public Enrollment build() {
            Enrollment enrollment = new Enrollment();
            enrollment.setId(id); enrollment.setStudent(student); enrollment.setCourse(course);
            enrollment.setEnrollDate(enrollDate); enrollment.setStatus(status);
            return enrollment;
        }
    }

    public static EnrollmentBuilder builder() {
        return new EnrollmentBuilder();
    }

    public enum EnrollmentStatus {
        ACTIVE, COMPLETED
    }
}
