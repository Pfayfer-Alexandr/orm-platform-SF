package com.ormplatform.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.Objects;

@Entity
@Table(name = "quiz_submissions")
public class QuizSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "taken_at")
    private LocalDateTime takenAt;

    private Integer score;

    private boolean passed;

    public QuizSubmission() {
    }

    public QuizSubmission(Quiz quiz, User student, LocalDateTime takenAt, Integer score, boolean passed) {
        this.quiz = quiz;
        this.student = student;
        this.takenAt = takenAt;
        this.score = score;
        this.passed = passed;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public LocalDateTime getTakenAt() {
        return takenAt;
    }

    public void setTakenAt(LocalDateTime takenAt) {
        this.takenAt = takenAt;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof QuizSubmission)) return false;
        QuizSubmission that = (QuizSubmission) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "QuizSubmission{id=" + id + ", score=" + score + ", passed=" + passed + "}";
    }

    public static class QuizSubmissionBuilder {
        private Quiz quiz;
        private User student;
        private LocalDateTime takenAt;
        private Integer score;
        private boolean passed;

        public QuizSubmissionBuilder quiz(Quiz quiz) {
            this.quiz = quiz;
            return this;
        }

        public QuizSubmissionBuilder student(User student) {
            this.student = student;
            return this;
        }

        public QuizSubmissionBuilder takenAt(LocalDateTime takenAt) {
            this.takenAt = takenAt;
            return this;
        }

        public QuizSubmissionBuilder score(Integer score) {
            this.score = score;
            return this;
        }

        public QuizSubmissionBuilder passed(boolean passed) {
            this.passed = passed;
            return this;
        }

        public QuizSubmission build() {
            QuizSubmission submission = new QuizSubmission();
            submission.setQuiz(quiz);
            submission.setStudent(student);
            submission.setTakenAt(takenAt);
            submission.setScore(score);
            submission.setPassed(passed);
            return submission;
        }
    }

    public static QuizSubmissionBuilder builder() {
        return new QuizSubmissionBuilder();
    }
}
