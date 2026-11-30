package com.ormplatform;

import com.ormplatform.entity.AnswerOption;
import com.ormplatform.entity.Course;
import com.ormplatform.entity.Module;
import com.ormplatform.entity.Question;
import com.ormplatform.entity.Quiz;
import com.ormplatform.entity.QuizSubmission;
import com.ormplatform.entity.User;
import com.ormplatform.repository.AnswerOptionRepository;
import com.ormplatform.repository.QuestionRepository;
import com.ormplatform.service.CourseService;
import com.ormplatform.service.ModuleService;
import com.ormplatform.service.QuestionService;
import com.ormplatform.service.QuizService;
import com.ormplatform.service.QuizSubmissionService;
import com.ormplatform.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@org.springframework.transaction.annotation.Transactional
class QuizServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired private QuizService quizService;
    @Autowired private QuizSubmissionService quizSubmissionService;
    @Autowired private QuestionService questionService;
    @Autowired private QuestionRepository questionRepository;
    @Autowired private AnswerOptionRepository answerOptionRepository;
    @Autowired private ModuleService moduleService;
    @Autowired private CourseService courseService;
    @Autowired private UserService userService;

    @Test
    void testCreateQuizAndSubmit() {
        User teacher = userService.createUser("Преподаватель", "t_quiz@test.com", User.Role.TEACHER);
        User student = userService.createUser("Студент", "s_quiz@test.com", User.Role.STUDENT);
        Course course = courseService.createCourse("Курс с тестом", "Описание", null, teacher.getId());
        Module module = moduleService.createModule(course.getId(), "Модуль", "Описание", 1);

        Quiz quiz = quizService.createQuiz(module.getId(), "Тест по модулю", 30);
        Question q = questionService.createQuestion(quiz.getId(), "Вопрос 1", Question.QuestionType.SINGLE_CHOICE);
        AnswerOption ao1 = answerOptionRepository.save(new AnswerOption(q, "Правильный", true));
        AnswerOption ao2 = answerOptionRepository.save(new AnswerOption(q, "Неправильный", false));

        assertThat(quiz.getId()).isNotNull();
        assertThat(quiz.getTitle()).isEqualTo("Тест по модулю");
        assertThat(quiz.getModule().getId()).isEqualTo(module.getId());

        QuizSubmission submission = quizSubmissionService.submit(quiz.getId(), student.getId(), Map.of(q.getId(), List.of(ao1.getId())));

        assertThat(submission.getId()).isNotNull();
        assertThat(submission.getScore()).isEqualTo(100);
        assertThat(submission.isPassed()).isTrue();
    }

    @Test
    void testQuizSubmissionFailed() {
        User teacher = userService.createUser("Преподаватель", "t_quiz_fail@test.com", User.Role.TEACHER);
        User student = userService.createUser("Студент", "s_quiz_fail@test.com", User.Role.STUDENT);
        Course course = courseService.createCourse("Курс не пройден", "Описание", null, teacher.getId());
        Module module = moduleService.createModule(course.getId(), "Модуль", "Описание", 1);
        Quiz quiz = quizService.createQuiz(module.getId(), "Тест", 30);
        Question q = questionService.createQuestion(quiz.getId(), "Вопрос 1", Question.QuestionType.SINGLE_CHOICE);
        AnswerOption ao1 = answerOptionRepository.save(new AnswerOption(q, "Правильный", true));
        AnswerOption ao2 = answerOptionRepository.save(new AnswerOption(q, "Неправильный", false));

        QuizSubmission submission = quizSubmissionService.submit(quiz.getId(), student.getId(), Map.of(q.getId(), List.of(ao2.getId())));

        assertThat(submission.isPassed()).isFalse();
        assertThat(submission.getScore()).isEqualTo(0);
    }

    @Test
    void testGetQuizSubmissionsByStudent() {
        User teacher = userService.createUser("Преподаватель", "t_quiz_student@test.com", User.Role.TEACHER);
        User student = userService.createUser("Студент", "s_quiz_student@test.com", User.Role.STUDENT);
        Course course = courseService.createCourse("Курс список тестов", "Описание", null, teacher.getId());
        Module module1 = moduleService.createModule(course.getId(), "Модуль 1", "Описание", 1);
        Module module2 = moduleService.createModule(course.getId(), "Модуль 2", "Описание", 2);
        Quiz quiz1 = quizService.createQuiz(module1.getId(), "Тест 1", 30);
        Quiz quiz2 = quizService.createQuiz(module2.getId(), "Тест 2", 30);

        Question q1 = questionService.createQuestion(quiz1.getId(), "Вопрос 1", Question.QuestionType.SINGLE_CHOICE);
        AnswerOption ao1 = answerOptionRepository.save(new AnswerOption(q1, "Правильный", true));

        Question q2 = questionService.createQuestion(quiz2.getId(), "Вопрос 2", Question.QuestionType.SINGLE_CHOICE);
        AnswerOption ao2 = answerOptionRepository.save(new AnswerOption(q2, "Правильный", true));

        quizSubmissionService.submit(quiz1.getId(), student.getId(), Map.of(q1.getId(), List.of(ao1.getId())));
        quizSubmissionService.submit(quiz2.getId(), student.getId(), Map.of(q2.getId(), List.of(ao2.getId())));

        List<QuizSubmission> submissions = quizSubmissionService.getByStudent(student.getId());

        assertThat(submissions).hasSize(2);
    }
}


