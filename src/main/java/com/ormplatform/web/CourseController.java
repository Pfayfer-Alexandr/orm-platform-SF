package com.ormplatform.web;

import com.ormplatform.entity.Course;
import com.ormplatform.service.CourseService;
import com.ormplatform.web.dto.CourseDto;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses")

public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseDto>> getAll() {
        List<CourseDto> courses = ((List<Course>) courseService.getAllCourses()).stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<CourseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(courseService.getCourseById(id)));
    }

    @GetMapping("/{id}/full")
    @Transactional(readOnly = true)
    public ResponseEntity<CourseDto> getFullStructure(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(courseService.getCourseWithFullStructure(id)));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<CourseDto> create(@RequestBody @Valid CourseCreateRequest request) {
        Course course = courseService.createCourse(request.getTitle(), request.getDescription(),
                request.getCategoryId(), request.getTeacherId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(course));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<CourseDto> update(@PathVariable Long id, @RequestBody @Valid CourseUpdateRequest request) {
        Course course = courseService.updateCourse(id, request.getTitle(), request.getDescription(), request.getCategoryId());
        return ResponseEntity.ok(toDto(course));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    private CourseDto toDto(Course course) {
        CourseDto dto = new CourseDto();
        dto.setId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setStartDate(course.getStartDate());
        dto.setDurationWeeks(course.getDurationWeeks());
        if (course.getCategory() != null) {
            dto.setCategoryId(course.getCategory().getId());
            dto.setCategoryName(course.getCategory().getName());
        }
        if (course.getTeacher() != null) {
            dto.setTeacherId(course.getTeacher().getId());
            dto.setTeacherName(course.getTeacher().getName());
        }
        return dto;
    }

    public static class CourseCreateRequest {
        private String title;
        private String description;
        private Long categoryId;
        private Long teacherId;
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public Long getTeacherId() { return teacherId; }
        public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
    }

    public static class CourseUpdateRequest {
        private String title;
        private String description;
        private Long categoryId;
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    }
}
