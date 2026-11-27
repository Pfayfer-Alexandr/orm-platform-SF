package com.ormplatform.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.Objects;

@Entity
@Table(name = "submissions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "assignment_id"}))
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(columnDefinition = "TEXT")
    private String content;

    private Integer score;

    @Column(length = 1000)
    private String feedback;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubmissionStatus status;

    public Submission() {
    }

    public Submission(Assignment assignment, User student, LocalDateTime submittedAt,
                      String content, SubmissionStatus status) {
        this.assignment = assignment;
        this.student = student;
        this.submittedAt = submittedAt;
        this.content = content;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Assignment getAssignment() {
        return assignment;
    }

    public void setAssignment(Assignment assignment) {
        this.assignment = assignment;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Submission)) return false;
        Submission that = (Submission) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Submission{id=" + id + ", status=" + status + "}";
    }

    public enum SubmissionStatus {
        SUBMITTED, GRADED, RETURNED
    }

    public static class SubmissionBuilder {
        private Assignment assignment;
        private User student;
        private LocalDateTime submittedAt;
        private String content;
        private SubmissionStatus status;

        public SubmissionBuilder assignment(Assignment assignment) {
            this.assignment = assignment;
            return this;
        }

        public SubmissionBuilder student(User student) {
            this.student = student;
            return this;
        }

        public SubmissionBuilder submittedAt(LocalDateTime submittedAt) {
            this.submittedAt = submittedAt;
            return this;
        }

        public SubmissionBuilder content(String content) {
            this.content = content;
            return this;
        }

        public SubmissionBuilder status(SubmissionStatus status) {
            this.status = status;
            return this;
        }

        public Submission build() {
            Submission submission = new Submission();
            submission.setAssignment(assignment);
            submission.setStudent(student);
            submission.setSubmittedAt(submittedAt);
            submission.setContent(content);
            submission.setStatus(status);
            return submission;
        }
    }

    public static SubmissionBuilder builder() {
        return new SubmissionBuilder();
    }
}
