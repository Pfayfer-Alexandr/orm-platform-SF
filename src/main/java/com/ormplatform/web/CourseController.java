package com.ormplatform.web;

import com.ormplatform.entity.Course;
import com.ormplatform.service.CourseService;
import com.ormplatform.web.dto.LessonDto;

import com.ormplatform.web.dto.CourseDto;
import com.ormplatform.web.dto.ModuleDto;
import com.ormplatform.web.dto.QuizDto;
import com.ormplatform.web.dto.TagDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<CourseDto>> getAll() {
        List<CourseDto> courses = courseService.getAllCourses().stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(courseService.getCourseById(id)));
    }

    @GetMapping("/{id}/full")
    public ResponseEntity<CourseDto> getFullStructure(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(courseService.getCourseWithFullStructure(id)));
    }

    @PostMapping
    public ResponseEntity<CourseDto> create(@RequestBody @Valid CourseCreateRequest request) {
        Course course = courseService.createCourse(request.getTitle(), request.getDescription(),
                request.getCategoryId(), request.getTeacherId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(course));
    }

    @PutMapping("/{id}")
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
        if (course.getModules() != null) {
            dto.setModules(course.getModules().stream().map(module -> {
                ModuleDto mDto = new ModuleDto();
                mDto.setId(module.getId());
                mDto.setTitle(module.getTitle());
                mDto.setDescription(module.getDescription());
                mDto.setOrderIndex(module.getOrderIndex());
                if (module.getCourse() != null) {
                    mDto.setCourseId(module.getCourse().getId());
                }
                if (module.getLessons() != null) {
                    mDto.setLessons(module.getLessons().stream().map(lesson -> {
                        LessonDto lDto = new LessonDto();
                        lDto.setId(lesson.getId());
                        lDto.setTitle(lesson.getTitle());
                        lDto.setContent(lesson.getContent());
                        lDto.setVideoUrl(lesson.getVideoUrl());
                        lDto.setOrderIndex(lesson.getOrderIndex());
                        if (lesson.getModule() != null) {
                            lDto.setModuleId(lesson.getModule().getId());
                        }
                        return lDto;
                    }).collect(Collectors.toList()));
                }

                if (module.getQuiz() != null) {
                    QuizDto qDto = new QuizDto();
                    qDto.setId(module.getQuiz().getId());
                    qDto.setTitle(module.getQuiz().getTitle());
                    qDto.setTimeLimitMinutes(module.getQuiz().getTimeLimitMinutes());
                    if (module.getQuiz().getModule() != null) {
                        qDto.setModuleId(module.getQuiz().getModule().getId());
                    }
                    mDto.setQuiz(qDto);
                }
                return mDto;
            }).collect(Collectors.toList()));
        }
        if (course.getTags() != null) {
            dto.setTags(course.getTags().stream().map(tag -> {
                TagDto tDto = new TagDto();
                tDto.setId(tag.getId());
                tDto.setName(tag.getName());
                return tDto;
            }).collect(Collectors.toSet()));
        }
        return dto;
    }

    public static class CourseCreateRequest {
        @NotBlank(message = "Название курса не должно быть пустым")
        @Size(max = 255, message = "Название курса должно быть не более 255 символов")
        private String title;

        @Size(max = 1000, message = "Описание должно быть не более 1000 символов")
        private String description;

        private Long categoryId;

        @NotNull(message = "ID преподавателя обязателен")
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
        @NotBlank(message = "Название курса не должно быть пустым")
        @Size(max = 255, message = "Название курса должно быть не более 255 символов")
        private String title;

        @Size(max = 1000, message = "Описание должно быть не более 1000 символов")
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
