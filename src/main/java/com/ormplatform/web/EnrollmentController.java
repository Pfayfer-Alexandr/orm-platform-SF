package com.ormplatform.web;

import com.ormplatform.entity.Course;
import com.ormplatform.entity.Enrollment;
import com.ormplatform.entity.User;
import com.ormplatform.service.EnrollmentService;
import com.ormplatform.web.dto.CourseDto;
import com.ormplatform.web.dto.EnrollmentDto;
import com.ormplatform.web.dto.UserDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/enrollments")

public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<EnrollmentDto> enroll(@RequestBody EnrollmentRequest request) {
        Enrollment enrollment = enrollmentService.enrollStudent(request.getCourseId(), request.getStudentId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(enrollment));
    }

    @DeleteMapping("/{courseId}/students/{studentId}")
    public ResponseEntity<Void> unenroll(@PathVariable Long courseId, @PathVariable Long studentId) {
        enrollmentService.unenrollStudent(courseId, studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/courses/{courseId}/students")
    @Transactional(readOnly = true)
    public ResponseEntity<List<UserDto>> getStudents(@PathVariable Long courseId) {
        List<UserDto> dtos = enrollmentService.getStudentsOfCourse(courseId).stream().map(this::userToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/students/{studentId}/courses")
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseDto>> getCourses(@PathVariable Long studentId) {
        List<CourseDto> dtos = enrollmentService.getCoursesOfStudent(studentId).stream().map(this::courseToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private EnrollmentDto toDto(Enrollment enrollment) {
        EnrollmentDto dto = new EnrollmentDto();
        dto.setId(enrollment.getId());
        dto.setStudentId(enrollment.getStudent().getId());
        dto.setStudentName(enrollment.getStudent().getName());
        dto.setCourseId(enrollment.getCourse().getId());
        dto.setCourseTitle(enrollment.getCourse().getTitle());
        dto.setEnrollDate(enrollment.getEnrollDate());
        dto.setStatus(EnrollmentDto.EnrollmentStatus.valueOf(enrollment.getStatus().name()));
        return dto;
    }

    private UserDto userToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(UserDto.Role.valueOf(user.getRole().name()));
        return dto;
    }

    private CourseDto courseToDto(Course course) {
        CourseDto dto = new CourseDto();
        dto.setId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        return dto;
    }

    public static class EnrollmentRequest {
        private Long courseId;
        private Long studentId;
        public Long getCourseId() { return courseId; }
        public void setCourseId(Long courseId) { this.courseId = courseId; }
        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
    }
}
