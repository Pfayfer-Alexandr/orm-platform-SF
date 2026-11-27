package com.ormplatform.web;

import com.ormplatform.entity.Lesson;
import com.ormplatform.service.LessonService;
import com.ormplatform.web.dto.LessonDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/lessons")

public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<LessonDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(lessonService.getById(id)));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<LessonDto> create(@RequestBody LessonCreateRequest request) {
        Lesson lesson = lessonService.createLesson(
                request.getModuleId(), request.getTitle(), request.getContent(),
                request.getVideoUrl(), request.getOrderIndex());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(lesson));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }

    private LessonDto toDto(Lesson lesson) {
        LessonDto dto = new LessonDto();
        dto.setId(lesson.getId());
        dto.setTitle(lesson.getTitle());
        dto.setContent(lesson.getContent());
        dto.setVideoUrl(lesson.getVideoUrl());
        dto.setOrderIndex(lesson.getOrderIndex());
        dto.setModuleId(lesson.getModule().getId());
        return dto;
    }

    public static class LessonCreateRequest {
        private Long moduleId;
        private String title;
        private String content;
        private String videoUrl;
        private Integer orderIndex;
        public Long getModuleId() { return moduleId; }
        public void setModuleId(Long moduleId) { this.moduleId = moduleId; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getVideoUrl() { return videoUrl; }
        public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
        public Integer getOrderIndex() { return orderIndex; }
        public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    }
}
