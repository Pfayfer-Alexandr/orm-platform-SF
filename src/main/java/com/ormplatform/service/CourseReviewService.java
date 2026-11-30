package com.ormplatform.service;

import com.ormplatform.entity.Course;
import com.ormplatform.entity.CourseReview;
import com.ormplatform.entity.User;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.exception.DuplicateCourseReviewException;
import com.ormplatform.repository.CourseRepository;
import com.ormplatform.repository.CourseReviewRepository;
import com.ormplatform.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CourseReviewService {

    private static final Logger log = LoggerFactory.getLogger(CourseReviewService.class);

    private final CourseReviewRepository courseReviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseReviewService(CourseReviewRepository courseReviewRepository, CourseRepository courseRepository,
                               UserRepository userRepository) {
        this.courseReviewRepository = courseReviewRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CourseReview createReview(Long courseId, Long studentId, Integer rating, String comment) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Курс не найден: id=" + courseId));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Студент не найден: id=" + studentId));

        if (courseReviewRepository.existsByCourseAndStudent(course, student)) {
            throw new DuplicateCourseReviewException("Отзыв для курса от этого студента уже существует: courseId=" + courseId + ", studentId=" + studentId);
        }

        CourseReview review = CourseReview.builder()
                .course(course)
                .student(student)
                .rating(rating)
                .comment(comment)
                .createdAt(LocalDateTime.now())
                .build();
        CourseReview saved = courseReviewRepository.save(review);
        log.info("Создан отзыв: id={}, courseId={}, studentId={}", saved.getId(), courseId, studentId);
        return saved;
    }

    public List<CourseReview> getByCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Курс не найден: id=" + courseId));
        return courseReviewRepository.findByCourse(course);
    }

    public List<CourseReview> getByStudent(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Студент не найден: id=" + studentId));
        return courseReviewRepository.findByStudent(student);
    }
}
