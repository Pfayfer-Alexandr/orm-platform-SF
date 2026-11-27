package com.ormplatform;

import com.ormplatform.entity.Course;
import com.ormplatform.entity.Module;
import com.ormplatform.entity.User;
import com.ormplatform.repository.CourseRepository;
import com.ormplatform.repository.ModuleRepository;
import com.ormplatform.repository.UserRepository;
import com.ormplatform.service.CourseService;
import com.ormplatform.service.ModuleService;
import com.ormplatform.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@Transactional
class CourseServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired private CourseService courseService;
    @Autowired private ModuleService moduleService;
    @Autowired private UserService userService;
    @Autowired private CourseRepository courseRepository;
    @Autowired private ModuleRepository moduleRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void testCreateCourseWithModulesCascade() {
        User teacher = userService.createUser("Преподаватель", "teacher@test.com", User.Role.TEACHER);

        Course course = courseService.createCourse("Тестовый курс", "Описание курса", null, teacher.getId());
        Module module = moduleService.createModule(course.getId(), "Модуль 1", "Первый модуль", 1);

        assertThat(course.getId()).isNotNull();
        assertThat(course.getTitle()).isEqualTo("Тестовый курс");
        assertThat(module.getId()).isNotNull();
        assertThat(module.getCourse().getId()).isEqualTo(course.getId());

        List<Module> modules = moduleRepository.findByCourseOrderByOrderIndexAsc(course);
        assertThat(modules).hasSize(1);
        assertThat(modules.get(0).getTitle()).isEqualTo("Модуль 1");
    }

    @Test
    void testReadCourseWithRelationships() {
        User teacher = userService.createUser("Преподаватель", "teacher2@test.com", User.Role.TEACHER);
        Course course = courseService.createCourse("Курс для чтения", "Описание", null, teacher.getId());
        Module module = moduleService.createModule(course.getId(), "Модуль", "Описание модуля", 1);

        Course found = courseService.getCourseWithFullStructure(course.getId());

        assertThat(found).isNotNull();
        assertThat(found.getModules()).hasSize(1);
        assertThat(found.getModules().get(0).getTitle()).isEqualTo("Модуль");
        assertThat(found.getTeacher().getId()).isEqualTo(teacher.getId());
    }

    @Test
    void testUpdateCourse() {
        User teacher = userService.createUser("Преподаватель", "teacher3@test.com", User.Role.TEACHER);
        Course course = courseService.createCourse("Старое название", "Старое описание", null, teacher.getId());

        Course updated = courseService.updateCourse(course.getId(), "Новое название", "Новое описание", null);

        assertThat(updated.getTitle()).isEqualTo("Новое название");
        assertThat(updated.getDescription()).isEqualTo("Новое описание");
        Course fromDb = courseRepository.findById(course.getId()).orElseThrow();
        assertThat(fromDb.getTitle()).isEqualTo("Новое название");
    }

    @Test
    void testDeleteCourseCascade() {
        User teacher = userService.createUser("Преподаватель", "teacher4@test.com", User.Role.TEACHER);
        Course course = courseService.createCourse("Для удаления", "Описание", null, teacher.getId());
        moduleService.createModule(course.getId(), "Модуль", "Описание", 1);

        courseService.deleteCourse(course.getId());

        assertThat(courseRepository.findById(course.getId())).isEmpty();
        assertThat(moduleRepository.findByCourseOrderByOrderIndexAsc(course)).isEmpty();
    }
}
