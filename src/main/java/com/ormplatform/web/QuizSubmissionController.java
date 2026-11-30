package com.ormplatform.web;

import com.ormplatform.entity.QuizSubmission;
import com.ormplatform.service.QuizSubmissionService;
import com.ormplatform.web.dto.QuizSubmissionDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/quiz-submissions")

public class QuizSubmissionController {

    private final QuizSubmissionService quizSubmissionService;

    public QuizSubmissionController(QuizSubmissionService quizSubmissionService) {
        this.quizSubmissionService = quizSubmissionService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<QuizSubmissionDto> submit(@RequestBody QuizSubmissionSubmitRequest request) {
        QuizSubmission submission = quizSubmissionService.submit(
                request.getQuizId(), request.getStudentId(), request.getAnswers());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(submission));
    }

    @GetMapping("/quizzes/{quizId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<QuizSubmissionDto>> getByQuiz(@PathVariable Long quizId) {
        List<QuizSubmissionDto> dtos = quizSubmissionService.getByQuiz(quizId).stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/students/{studentId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<QuizSubmissionDto>> getByStudent(@PathVariable Long studentId) {
        List<QuizSubmissionDto> dtos = quizSubmissionService.getByStudent(studentId).stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private QuizSubmissionDto toDto(QuizSubmission submission) {
        QuizSubmissionDto dto = new QuizSubmissionDto();
        dto.setId(submission.getId());
        dto.setQuizId(submission.getQuiz().getId());
        dto.setStudentId(submission.getStudent().getId());
        dto.setStudentName(submission.getStudent().getName());
        dto.setTakenAt(submission.getTakenAt());
        dto.setScore(submission.getScore());
        dto.setPassed(submission.isPassed());
        return dto;
    }

    public static class QuizSubmissionSubmitRequest {
        private Long quizId;
        private Long studentId;
        private Map<Long, List<Long>> answers;
        public Long getQuizId() { return quizId; }
        public void setQuizId(Long quizId) { this.quizId = quizId; }
        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public Map<Long, List<Long>> getAnswers() { return answers; }
        public void setAnswers(Map<Long, List<Long>> answers) { this.answers = answers; }
    }
}

