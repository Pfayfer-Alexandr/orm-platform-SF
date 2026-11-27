package com.ormplatform.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.Objects;

@Entity
@Table(name = "course_reviews",
        uniqueConstraints = @UniqueConstraint(columnNames = {"course_id", "student_id"}))
public class CourseReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(nullable = false)
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public CourseReview() {
    }

    public CourseReview(Course course, User student, Integer rating, String comment, LocalDateTime createdAt) {
        this.course = course;
        this.student = student;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CourseReview)) return false;
        CourseReview that = (CourseReview) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "CourseReview{id=" + id + ", rating=" + rating + "}";
    }

    public static class CourseReviewBuilder {
        private Course course;
        private User student;
        private Integer rating;
        private String comment;
        private LocalDateTime createdAt;

        public CourseReviewBuilder course(Course course) {
            this.course = course;
            return this;
        }

        public CourseReviewBuilder student(User student) {
            this.student = student;
            return this;
        }

        public CourseReviewBuilder rating(Integer rating) {
            this.rating = rating;
            return this;
        }

        public CourseReviewBuilder comment(String comment) {
            this.comment = comment;
            return this;
        }

        public CourseReviewBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public CourseReview build() {
            CourseReview review = new CourseReview();
            review.setCourse(course);
            review.setStudent(student);
            review.setRating(rating);
            review.setComment(comment);
            review.setCreatedAt(createdAt);
            return review;
        }
    }

    public static CourseReviewBuilder builder() {
        return new CourseReviewBuilder();
    }
}
