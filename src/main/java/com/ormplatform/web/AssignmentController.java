package com.ormplatform.web;

import com.ormplatform.entity.Assignment;
import com.ormplatform.service.AssignmentService;
import com.ormplatform.web.dto.AssignmentDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/assignments")

public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<AssignmentDto>> getAll() {
        List<AssignmentDto> dtos = ((List<Assignment>) assignmentService.getAllAssignments()).stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<AssignmentDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(assignmentService.getById(id)));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<AssignmentDto> create(@RequestBody AssignmentCreateRequest request) {
        Assignment assignment = assignmentService.createAssignment(
                request.getLessonId(), request.getTitle(), request.getDescription(),
                request.getDueDate(), request.getMaxScore());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(assignment));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }

    private AssignmentDto toDto(Assignment assignment) {
        AssignmentDto dto = new AssignmentDto();
        dto.setId(assignment.getId());
        dto.setTitle(assignment.getTitle());
        dto.setDescription(assignment.getDescription());
        dto.setDueDate(assignment.getDueDate());
        dto.setMaxScore(assignment.getMaxScore());
        dto.setLessonId(assignment.getLesson().getId());
        return dto;
    }

    public static class AssignmentCreateRequest {
        private Long lessonId;
        private String title;
        private String description;
        private java.time.LocalDateTime dueDate;
        private Integer maxScore;
        public Long getLessonId() { return lessonId; }
        public void setLessonId(Long lessonId) { this.lessonId = lessonId; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public java.time.LocalDateTime getDueDate() { return dueDate; }
        public void setDueDate(java.time.LocalDateTime dueDate) { this.dueDate = dueDate; }
        public Integer getMaxScore() { return maxScore; }
        public void setMaxScore(Integer maxScore) { this.maxScore = maxScore; }
    }
}
