package com.ormplatform.service;

import com.ormplatform.entity.Course;
import com.ormplatform.entity.Enrollment;
import com.ormplatform.entity.User;
import com.ormplatform.exception.DuplicateEnrollmentException;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.CourseRepository;
import com.ormplatform.repository.EnrollmentRepository;
import com.ormplatform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceUnitTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void enrollStudent_Success() {
        Course course = Course.builder().id(1L).title("Java").build();
        User student = User.builder().id(2L).email("student@test.com").build();

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));
        when(enrollmentRepository.existsByStudentAndCourse(student, course)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> {
            Enrollment e = inv.getArgument(0);
            e.setId(100L);
            return e;
        });

        Enrollment enrollment = enrollmentService.enrollStudent(1L, 2L);
        assertNotNull(enrollment);
        assertEquals(100L, enrollment.getId());
        assertEquals(course, enrollment.getCourse());
        assertEquals(student, enrollment.getStudent());
        verify(courseRepository).findById(1L);
        verify(userRepository).findById(2L);
        verify(enrollmentRepository).existsByStudentAndCourse(student, course);
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    void enrollStudent_AlreadyEnrolled_ThrowsDuplicateException() {
        Course course = Course.builder().id(1L).build();
        User student = User.builder().id(2L).build();

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));
        when(enrollmentRepository.existsByStudentAndCourse(student, course)).thenReturn(true);

        assertThrows(DuplicateEnrollmentException.class, () -> enrollmentService.enrollStudent(1L, 2L));
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void unenrollStudent_Success() {
        Course course = Course.builder().id(1L).build();
        User student = User.builder().id(2L).build();
        Enrollment enrollment = Enrollment.builder().id(5L).course(course).student(student).build();

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));
        when(enrollmentRepository.findByStudentAndCourse(student, course)).thenReturn(Optional.of(enrollment));
        doNothing().when(enrollmentRepository).delete(enrollment);

        enrollmentService.unenrollStudent(1L, 2L);
        verify(enrollmentRepository).delete(enrollment);
    }

    @Test
    void getStudentsOfCourse_Success() {
        Course course = Course.builder().id(1L).build();
        User student = User.builder().id(2L).email("alice@test.com").build();
        Enrollment enrollment = Enrollment.builder().course(course).student(student).build();

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByCourse(course)).thenReturn(List.of(enrollment));

        List<User> students = enrollmentService.getStudentsOfCourse(1L);
        assertEquals(1, students.size());
        assertEquals(student, students.get(0));
    }

    @Test
    void getCoursesOfStudent_Success() {
        Course course = Course.builder().id(1L).title("Java").build();
        User student = User.builder().id(2L).build();
        Enrollment enrollment = Enrollment.builder().course(course).student(student).build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(student));
        when(enrollmentRepository.findByStudent(student)).thenReturn(List.of(enrollment));

        List<Course> courses = enrollmentService.getCoursesOfStudent(2L);
        assertEquals(1, courses.size());
        assertEquals(course, courses.get(0));
    }
}
