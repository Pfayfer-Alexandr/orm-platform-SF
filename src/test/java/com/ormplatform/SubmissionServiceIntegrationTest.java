package com.ormplatform;

import com.ormplatform.entity.Assignment;
import com.ormplatform.entity.Course;
import com.ormplatform.entity.Lesson;
import com.ormplatform.entity.Module;
import com.ormplatform.entity.Submission;
import com.ormplatform.entity.User;
import com.ormplatform.exception.DuplicateSubmissionException;
import com.ormplatform.service.AssignmentService;
import com.ormplatform.service.CourseService;
import com.ormplatform.service.LessonService;
import com.ormplatform.service.ModuleService;
import com.ormplatform.service.SubmissionService;
import com.ormplatform.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@org.springframework.transaction.annotation.Transactional
class SubmissionServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired private SubmissionService submissionService;
    @Autowired private AssignmentService assignmentService;
    @Autowired private LessonService lessonService;
    @Autowired private ModuleService moduleService;
    @Autowired private CourseService courseService;
    @Autowired private UserService userService;

    @Test
    void testSubmitAndGradeAssignment() {
        User teacher = userService.createUser("Преподаватель", "t_sub@test.com", User.Role.TEACHER);
        User student = userService.createUser("Студент", "s_sub@test.com", User.Role.STUDENT);
        Course course = courseService.createCourse("Курс сдачи", "Описание", null, teacher.getId());
        Module module = moduleService.createModule(course.getId(), "Модуль", "Описание", 1);
        Lesson lesson = lessonService.createLesson(module.getId(), "Урок", "Контент", null, 1);
        Assignment assignment = assignmentService.createAssignment(lesson.getId(), "Задание", "Описание",
                java.time.LocalDateTime.now().plusDays(7), 100);

        Submission submission = submissionService.submit(assignment.getId(), student.getId(), "Мое решение");

        assertThat(submission.getId()).isNotNull();
        assertThat(submission.getStatus()).isEqualTo(Submission.SubmissionStatus.SUBMITTED);
        assertThat(submission.getContent()).isEqualTo("Мое решение");

        Submission graded = submissionService.grade(submission.getId(), 85, "Молодец!");

        assertThat(graded.getScore()).isEqualTo(85);
        assertThat(graded.getFeedback()).isEqualTo("Молодец!");
        assertThat(graded.getStatus()).isEqualTo(Submission.SubmissionStatus.GRADED);
    }

    @Test
    void testDuplicateSubmissionRejected() {
        User teacher = userService.createUser("Преподаватель", "t_dup_sub@test.com", User.Role.TEACHER);
        User student = userService.createUser("Студент", "s_dup_sub@test.com", User.Role.STUDENT);
        Course course = courseService.createCourse("Курс дубль сабмит", "Описание", null, teacher.getId());
        Module module = moduleService.createModule(course.getId(), "Модуль", "Описание", 1);
        Lesson lesson = lessonService.createLesson(module.getId(), "Урок", "Контент", null, 1);
        Assignment assignment = assignmentService.createAssignment(lesson.getId(), "Задание", "Описание",
                java.time.LocalDateTime.now().plusDays(7), 100);
        submissionService.submit(assignment.getId(), student.getId(), "Решение 1");

        assertThrows(DuplicateSubmissionException.class,
                () -> submissionService.submit(assignment.getId(), student.getId(), "Решение 2"));
    }

    @Test
    void testGetSubmissionsByAssignment() {
        User teacher = userService.createUser("Преподаватель", "t_assign_sub@test.com", User.Role.TEACHER);
        User student1 = userService.createUser("Студент 1", "s1_assign_sub@test.com", User.Role.STUDENT);
        User student2 = userService.createUser("Студент 2", "s2_assign_sub@test.com", User.Role.STUDENT);
        Course course = courseService.createCourse("Курс список сабмитов", "Описание", null, teacher.getId());
        Module module = moduleService.createModule(course.getId(), "Модуль", "Описание", 1);
        Lesson lesson = lessonService.createLesson(module.getId(), "Урок", "Контент", null, 1);
        Assignment assignment = assignmentService.createAssignment(lesson.getId(), "Задание", "Описание",
                java.time.LocalDateTime.now().plusDays(7), 100);
        submissionService.submit(assignment.getId(), student1.getId(), "Решение 1");
        submissionService.submit(assignment.getId(), student2.getId(), "Решение 2");

        List<Submission> submissions = submissionService.getByAssignment(assignment.getId());

        assertThat(submissions).hasSize(2);
    }
}
