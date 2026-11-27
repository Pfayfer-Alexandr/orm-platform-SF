package com.ormplatform;

import com.ormplatform.entity.Course;
import com.ormplatform.entity.Enrollment;
import com.ormplatform.entity.User;
import com.ormplatform.exception.DuplicateEnrollmentException;
import com.ormplatform.repository.EnrollmentRepository;
import com.ormplatform.service.CourseService;
import com.ormplatform.service.EnrollmentService;
import com.ormplatform.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@org.springframework.transaction.annotation.Transactional
class EnrollmentServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired private EnrollmentService enrollmentService;
    @Autowired private CourseService courseService;
    @Autowired private UserService userService;
    @Autowired private EnrollmentRepository enrollmentRepository;

    @Test
    void testEnrollStudentWithUniquenessCheck() {
        User teacher = userService.createUser("Преподаватель", "t_enroll@test.com", User.Role.TEACHER);
        User student = userService.createUser("Студент", "s_enroll@test.com", User.Role.STUDENT);
        Course course = courseService.createCourse("Курс для записи", "Описание", null, teacher.getId());

        Enrollment enrollment = enrollmentService.enrollStudent(course.getId(), student.getId());

        assertThat(enrollment.getId()).isNotNull();
        assertThat(enrollment.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.ACTIVE);
        assertThat(enrollmentRepository.existsByStudentAndCourse(student, course)).isTrue();
    }

    @Test
    void testDuplicateEnrollmentRejected() {
        User teacher = userService.createUser("Преподаватель", "t_dup@test.com", User.Role.TEACHER);
        User student = userService.createUser("Студент", "s_dup@test.com", User.Role.STUDENT);
        Course course = courseService.createCourse("Курс дубль", "Описание", null, teacher.getId());
        enrollmentService.enrollStudent(course.getId(), student.getId());

        assertThrows(DuplicateEnrollmentException.class,
                () -> enrollmentService.enrollStudent(course.getId(), student.getId()));
    }

    @Test
    void testGetStudentsOfCourse() {
        User teacher = userService.createUser("Преподаватель", "t_students@test.com", User.Role.TEACHER);
        User student1 = userService.createUser("Студент 1", "s1_students@test.com", User.Role.STUDENT);
        User student2 = userService.createUser("Студент 2", "s2_students@test.com", User.Role.STUDENT);
        Course course = courseService.createCourse("Курс со студентами", "Описание", null, teacher.getId());
        enrollmentService.enrollStudent(course.getId(), student1.getId());
        enrollmentService.enrollStudent(course.getId(), student2.getId());

        List<User> students = enrollmentService.getStudentsOfCourse(course.getId());

        assertThat(students).hasSize(2);
        assertThat(students).extracting(User::getEmail).contains("s1_students@test.com", "s2_students@test.com");
    }
}
