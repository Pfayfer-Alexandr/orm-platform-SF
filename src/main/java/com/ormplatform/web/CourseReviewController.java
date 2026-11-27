package com.ormplatform.web;

import com.ormplatform.entity.CourseReview;
import com.ormplatform.service.CourseReviewService;
import com.ormplatform.web.dto.CourseReviewDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/course-reviews")

public class CourseReviewController {

    private final CourseReviewService courseReviewService;

    public CourseReviewController(CourseReviewService courseReviewService) {
        this.courseReviewService = courseReviewService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<CourseReviewDto> create(@RequestBody CourseReviewCreateRequest request) {
        CourseReview review = courseReviewService.createReview(
                request.getCourseId(), request.getStudentId(), request.getRating(), request.getComment());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(review));
    }

    @GetMapping("/courses/{courseId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseReviewDto>> getByCourse(@PathVariable Long courseId) {
        List<CourseReviewDto> dtos = courseReviewService.getByCourse(courseId).stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/students/{studentId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseReviewDto>> getByStudent(@PathVariable Long studentId) {
        List<CourseReviewDto> dtos = courseReviewService.getByStudent(studentId).stream()
                .map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private CourseReviewDto toDto(CourseReview review) {
        CourseReviewDto dto = new CourseReviewDto();
        dto.setId(review.getId());
        dto.setCourseId(review.getCourse().getId());
        dto.setStudentId(review.getStudent().getId());
        dto.setStudentName(review.getStudent().getName());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setCreatedAt(review.getCreatedAt());
        return dto;
    }

    public static class CourseReviewCreateRequest {
        private Long courseId;
        private Long studentId;
        private Integer rating;
        private String comment;
        public Long getCourseId() { return courseId; }
        public void setCourseId(Long courseId) { this.courseId = courseId; }
        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
    }
}
