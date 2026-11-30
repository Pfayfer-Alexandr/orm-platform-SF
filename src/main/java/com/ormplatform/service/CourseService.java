package com.ormplatform.service;

import com.ormplatform.entity.Course;
import com.ormplatform.entity.Module;
import com.ormplatform.entity.Lesson;
import com.ormplatform.entity.Category;
import com.ormplatform.entity.User;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.CourseRepository;
import com.ormplatform.repository.ModuleRepository;
import com.ormplatform.repository.LessonRepository;
import com.ormplatform.repository.CategoryRepository;
import com.ormplatform.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private static final Logger log = LoggerFactory.getLogger(CourseService.class);

    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CourseService(CourseRepository courseRepository, ModuleRepository moduleRepository,
                         LessonRepository lessonRepository, CategoryRepository categoryRepository,
                         UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Курс не найден: id=" + id));
    }

    @Transactional(readOnly = true)
    public Course getCourseWithFullStructure(Long id) {
        Course course = courseRepository.findWithModulesAndLessons(id)
                .orElseThrow(() -> new EntityNotFoundException("Курс не найден: id=" + id));
        if (course.getModules() != null) {
            course.getModules().size();
            for (com.ormplatform.entity.Module module : course.getModules()) {
                if (module.getLessons() != null) {
                    module.getLessons().size();
                }
            }
        }
        if (course.getTags() != null) {
            course.getTags().size();
        }
        return course;
    }

    @Transactional
    public Course createCourse(String title, String description, Long categoryId, Long teacherId) {
        Category category = (categoryId != null) ? categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Категория не найдена: id=" + categoryId)) : null;
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new EntityNotFoundException("Преподаватель не найден: id=" + teacherId));

        Course course = Course.builder()
                .title(title)
                .description(description)
                .category(category)
                .teacher(teacher)
                .build();
        Course saved = courseRepository.save(course);
        log.info("Создан курс: id={}, title={}, teacherId={}", saved.getId(), saved.getTitle(), teacherId);
        return saved;
    }

    @Transactional
    public Module addModule(Long courseId, String title, String description, Integer orderIndex) {
        Course course = getCourseById(courseId);
        Module module = Module.builder()
                .course(course)
                .title(title)
                .description(description)
                .orderIndex(orderIndex)
                .build();
        Module saved = moduleRepository.save(module);
        course.getModules().add(saved);
        log.info("В курс id={} добавлен модуль: id={}", courseId, saved.getId());
        return saved;
    }

    @Transactional
    public Lesson addLesson(Long moduleId, String title, String content, String videoUrl, Integer orderIndex) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new EntityNotFoundException("Модуль не найден: id=" + moduleId));
        Lesson lesson = Lesson.builder()
                .module(module)
                .title(title)
                .content(content)
                .videoUrl(videoUrl)
                .orderIndex(orderIndex)
                .build();
        Lesson saved = lessonRepository.save(lesson);
        module.getLessons().add(saved);
        log.info("В модуль id={} добавлен урок: id={}", moduleId, saved.getId());
        return saved;
    }

    @Transactional
    public Course updateCourse(Long id, String title, String description, Long categoryId) {
        Course course = getCourseById(id);
        if (title != null) course.setTitle(title);
        if (description != null) course.setDescription(description);
        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new EntityNotFoundException("Категория не найдена: id=" + categoryId));
            course.setCategory(category);
        }
        return courseRepository.save(course);
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = getCourseById(id);
        courseRepository.delete(course);
        log.info("Удалён курс: id={} (каскадно удалены модули, уроки, задания)", id);
    }
}
