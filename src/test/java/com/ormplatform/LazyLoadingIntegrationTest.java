package com.ormplatform;

import com.ormplatform.entity.Course;
import com.ormplatform.entity.Module;
import com.ormplatform.entity.User;
import com.ormplatform.repository.CourseRepository;
import com.ormplatform.service.CourseService;
import com.ormplatform.service.ModuleService;
import com.ormplatform.service.UserService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@org.springframework.transaction.annotation.Transactional
class LazyLoadingIntegrationTest extends AbstractIntegrationTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired private CourseService courseService;
    @Autowired private ModuleService moduleService;
    @Autowired private UserService userService;
    @Autowired private CourseRepository courseRepository;

    @Test
    void testLazyInitializationExceptionOutsideTransaction() {
        User teacher = userService.createUser("Преподаватель", "t_lazy@test.com", User.Role.TEACHER);
        Course course = courseService.createCourse("Курс ленивой загрузки", "Описание", null, teacher.getId());
        moduleService.createModule(course.getId(), "Модуль", "Описание", 1);

        entityManager.clear();
        Course detached = courseRepository.findById(course.getId())
                .orElseThrow(() -> new IllegalStateException("Курс не найден"));
        entityManager.detach(detached);

        assertThrows(LazyInitializationException.class, () -> detached.getModules().size());
    }

    @Test
    void testJoinFetchEagerLoading() {
        User teacher = userService.createUser("Преподаватель", "t_fetch@test.com", User.Role.TEACHER);
        Course course = courseService.createCourse("Курс с fetch join", "Описание", null, teacher.getId());
        moduleService.createModule(course.getId(), "Модуль 1", "Описание", 1);
        moduleService.createModule(course.getId(), "Модуль 2", "Описание", 2);

        Course found = courseRepository.findWithFullStructure(course.getId()).orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getModules()).hasSize(2);
    }
}
