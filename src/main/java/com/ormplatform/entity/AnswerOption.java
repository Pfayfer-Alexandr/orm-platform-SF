package com.ormplatform.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "answer_options")
public class AnswerOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(nullable = false)
    private boolean isCorrect;

    public AnswerOption() {
    }

    public AnswerOption(Question question, String text, boolean isCorrect) {
        this.question = question;
        this.text = text;
        this.isCorrect = isCorrect;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setCorrect(boolean correct) {
        isCorrect = correct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AnswerOption)) return false;
        AnswerOption that = (AnswerOption) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "AnswerOption{id=" + id + ", text='" + text + "', isCorrect=" + isCorrect + "}";
    }

    public static class AnswerOptionBuilder {
        private Question question;
        private String text;
        private boolean isCorrect;

        public AnswerOptionBuilder question(Question question) {
            this.question = question;
            return this;
        }

        public AnswerOptionBuilder text(String text) {
            this.text = text;
            return this;
        }

        public AnswerOptionBuilder correct(boolean isCorrect) {
            this.isCorrect = isCorrect;
            return this;
        }

        public AnswerOption build() {
            AnswerOption answerOption = new AnswerOption();
            answerOption.setQuestion(question);
            answerOption.setText(text);
            answerOption.setCorrect(isCorrect);
            return answerOption;
        }
    }

    public static AnswerOptionBuilder builder() {
        return new AnswerOptionBuilder();
    }
}
