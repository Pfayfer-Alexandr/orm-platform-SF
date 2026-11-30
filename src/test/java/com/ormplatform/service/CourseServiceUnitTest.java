package com.ormplatform.service;

import com.ormplatform.entity.Category;
import com.ormplatform.entity.Course;
import com.ormplatform.entity.User;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.CategoryRepository;
import com.ormplatform.repository.CourseRepository;
import com.ormplatform.repository.LessonRepository;
import com.ormplatform.repository.ModuleRepository;
import com.ormplatform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceUnitTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private ModuleRepository moduleRepository;
    @Mock
    private LessonRepository lessonRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void createCourse_Success() {
        Long categoryId = 1L;
        Long teacherId = 2L;
        Category category = Category.builder().id(categoryId).name("Programming").build();
        User teacher = User.builder().id(teacherId).email("teacher@test.com").build();

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(userRepository.findById(teacherId)).thenReturn(Optional.of(teacher));
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> {
            Course c = invocation.getArgument(0);
            c.setId(10L);
            return c;
        });

        Course created = courseService.createCourse("Java Course", "Learn Java", categoryId, teacherId);

        assertNotNull(created);
        assertEquals(10L, created.getId());
        assertEquals("Java Course", created.getTitle());
        verify(categoryRepository).findById(categoryId);
        verify(userRepository).findById(teacherId);
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    void createCourse_CategoryNotFound_ThrowsException() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () ->
                courseService.createCourse("Java", "Desc", 1L, 2L)
        );
        verify(categoryRepository).findById(1L);
        verifyNoInteractions(userRepository);
        verify(courseRepository, never()).save(any());
    }

    @Test
    void getCourseById_Success() {
        Course course = Course.builder().id(1L).title("Spring Boot").build();
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        Course found = courseService.getCourseById(1L);
        assertNotNull(found);
        assertEquals(1L, found.getId());
        verify(courseRepository).findById(1L);
    }

    @Test
    void getCourseById_NotFound_ThrowsException() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> courseService.getCourseById(99L));
        verify(courseRepository).findById(99L);
    }

    @Test
    void updateCourse_Success() {
        Course existing = Course.builder().id(1L).title("Old").build();
        Category cat = Category.builder().id(2L).name("Cat").build();

        when(courseRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(cat));
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));

        Course updated = courseService.updateCourse(1L, "New", "Desc", 2L);
        assertNotNull(updated);
        assertEquals("New", updated.getTitle());
        verify(courseRepository).findById(1L);
        verify(categoryRepository).findById(2L);
        verify(courseRepository).save(existing);
    }

    @Test
    void deleteCourse_Success() {
        Course course = Course.builder().id(1L).build();
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        doNothing().when(courseRepository).delete(course);

        courseService.deleteCourse(1L);
        verify(courseRepository).findById(1L);
        verify(courseRepository).delete(course);
    }
}
