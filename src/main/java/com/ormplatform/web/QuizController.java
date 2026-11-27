package com.ormplatform.web;

import com.ormplatform.entity.Quiz;
import com.ormplatform.service.QuizService;
import com.ormplatform.web.dto.QuizDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quizzes")

public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<QuizDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(quizService.getById(id)));
    }

    @GetMapping("/modules/{moduleId}")
    @Transactional(readOnly = true)
    public ResponseEntity<QuizDto> getByModule(@PathVariable Long moduleId) {
        return ResponseEntity.ok(toDto(quizService.getByModule(moduleId)));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<QuizDto> create(@RequestBody QuizCreateRequest request) {
        Quiz quiz = quizService.createQuiz(request.getModuleId(), request.getTitle(), request.getTimeLimitMinutes());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(quiz));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.noContent().build();
    }

    private QuizDto toDto(Quiz quiz) {
        QuizDto dto = new QuizDto();
        dto.setId(quiz.getId());
        dto.setTitle(quiz.getTitle());
        dto.setTimeLimitMinutes(quiz.getTimeLimitMinutes());
        dto.setModuleId(quiz.getModule().getId());
        return dto;
    }

    public static class QuizCreateRequest {
        private Long moduleId;
        private String title;
        private Integer timeLimitMinutes;
        public Long getModuleId() { return moduleId; }
        public void setModuleId(Long moduleId) { this.moduleId = moduleId; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public Integer getTimeLimitMinutes() { return timeLimitMinutes; }
        public void setTimeLimitMinutes(Integer timeLimitMinutes) { this.timeLimitMinutes = timeLimitMinutes; }
    }
}
