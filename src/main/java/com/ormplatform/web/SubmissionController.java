package com.ormplatform.web;

import com.ormplatform.entity.Submission;
import com.ormplatform.service.SubmissionService;
import com.ormplatform.web.dto.SubmissionDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/submissions")

public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<SubmissionDto> submit(@RequestBody SubmissionSubmitRequest request) {
        Submission submission = submissionService.submit(
                request.getAssignmentId(), request.getStudentId(), request.getContent());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(submission));
    }

    @PutMapping("/{id}/grade")
    @Transactional
    public ResponseEntity<SubmissionDto> grade(@PathVariable Long id,
                                                @RequestBody SubmissionGradeRequest request) {
        Submission submission = submissionService.grade(id, request.getScore(), request.getFeedback());
        return ResponseEntity.ok(toDto(submission));
    }

    @GetMapping("/assignments/{assignmentId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<SubmissionDto>> getByAssignment(@PathVariable Long assignmentId) {
        List<SubmissionDto> dtos = submissionService.getByAssignment(assignmentId).stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/students/{studentId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<SubmissionDto>> getByStudent(@PathVariable Long studentId) {
        List<SubmissionDto> dtos = submissionService.getByStudent(studentId).stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private SubmissionDto toDto(Submission submission) {
        SubmissionDto dto = new SubmissionDto();
        dto.setId(submission.getId());
        dto.setAssignmentId(submission.getAssignment().getId());
        dto.setStudentId(submission.getStudent().getId());
        dto.setStudentName(submission.getStudent().getName());
        dto.setSubmittedAt(submission.getSubmittedAt());
        dto.setContent(submission.getContent());
        dto.setScore(submission.getScore());
        dto.setFeedback(submission.getFeedback());
        dto.setStatus(SubmissionDto.SubmissionStatus.valueOf(submission.getStatus().name()));
        return dto;
    }

    public static class SubmissionSubmitRequest {
        private Long assignmentId;
        private Long studentId;
        private String content;
        public Long getAssignmentId() { return assignmentId; }
        public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }
        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }

    public static class SubmissionGradeRequest {
        private Integer score;
        private String feedback;
        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }
        public String getFeedback() { return feedback; }
        public void setFeedback(String feedback) { this.feedback = feedback; }
    }
}
