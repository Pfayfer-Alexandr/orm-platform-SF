package com.ormplatform.web;

import com.ormplatform.entity.Question;
import com.ormplatform.service.QuestionService;
import com.ormplatform.web.dto.QuestionDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/questions")

public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<QuestionDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(questionService.getById(id)));
    }

    @GetMapping("/quizzes/{quizId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<QuestionDto>> getByQuiz(@PathVariable Long quizId) {
        List<QuestionDto> dtos = questionService.getByQuiz(quizId).stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<QuestionDto> create(@RequestBody QuestionCreateRequest request) {
        Question question = questionService.createQuestion(
                request.getQuizId(), request.getText(), Question.QuestionType.valueOf(request.getType()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(question));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    private QuestionDto toDto(Question question) {
        QuestionDto dto = new QuestionDto();
        dto.setId(question.getId());
        dto.setText(question.getText());
        dto.setType(QuestionDto.QuestionType.valueOf(question.getType().name()));
        dto.setQuizId(question.getQuiz().getId());
        return dto;
    }

    public static class QuestionCreateRequest {
        private Long quizId;
        private String text;
        private String type;
        public Long getQuizId() { return quizId; }
        public void setQuizId(Long quizId) { this.quizId = quizId; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }
}

