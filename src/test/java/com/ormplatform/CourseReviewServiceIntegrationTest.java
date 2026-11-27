package com.ormplatform;

import com.ormplatform.entity.Course;
import com.ormplatform.entity.CourseReview;
import com.ormplatform.entity.User;
import com.ormplatform.service.CourseReviewService;
import com.ormplatform.service.CourseService;
import com.ormplatform.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@org.springframework.transaction.annotation.Transactional
class CourseReviewServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired private CourseReviewService courseReviewService;
    @Autowired private CourseService courseService;
    @Autowired private UserService userService;

    @Test
    void testCreateAndReadReviews() {
        User teacher = userService.createUser("Преподаватель", "t_review@test.com", User.Role.TEACHER);
        User student1 = userService.createUser("Студент 1", "s1_review@test.com", User.Role.STUDENT);
        User student2 = userService.createUser("Студент 2", "s2_review@test.com", User.Role.STUDENT);
        Course course = courseService.createCourse("Курс отзывов", "Описание", null, teacher.getId());

        CourseReview review1 = courseReviewService.createReview(course.getId(), student1.getId(), 5, "Отлично!");
        CourseReview review2 = courseReviewService.createReview(course.getId(), student2.getId(), 4, "Хорошо");

        assertThat(review1.getId()).isNotNull();
        assertThat(review1.getRating()).isEqualTo(5);
        assertThat(review2.getRating()).isEqualTo(4);

        List<CourseReview> reviews = courseReviewService.getByCourse(course.getId());

        assertThat(reviews).hasSize(2);
        assertThat(reviews).extracting(CourseReview::getRating).containsExactlyInAnyOrder(5, 4);
    }

    @Test
    void testGetReviewsByStudent() {
        User teacher = userService.createUser("Преподаватель", "t_review_student@test.com", User.Role.TEACHER);
        User student = userService.createUser("Студент", "s_review_student@test.com", User.Role.STUDENT);
        Course course1 = courseService.createCourse("Курс 1", "Описание", null, teacher.getId());
        Course course2 = courseService.createCourse("Курс 2", "Описание", null, teacher.getId());
        courseReviewService.createReview(course1.getId(), student.getId(), 5, "Курс 1 отзыв");
        courseReviewService.createReview(course2.getId(), student.getId(), 3, "Курс 2 отзыв");

        List<CourseReview> reviews = courseReviewService.getByStudent(student.getId());

        assertThat(reviews).hasSize(2);
    }
}
