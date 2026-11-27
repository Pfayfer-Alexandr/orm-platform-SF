package com.ormplatform.service;

import com.ormplatform.entity.Course;
import com.ormplatform.entity.Module;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.CourseRepository;
import com.ormplatform.repository.ModuleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ModuleService {

    private static final Logger log = LoggerFactory.getLogger(ModuleService.class);

    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;

    public ModuleService(ModuleRepository moduleRepository, CourseRepository courseRepository) {
        this.moduleRepository = moduleRepository;
        this.courseRepository = courseRepository;
    }

    public Module getById(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Модуль не найден: id=" + id));
    }

    @Transactional
    public Module createModule(Long courseId, String title, String description, Integer orderIndex) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Курс не найден: id=" + courseId));
        Module module = Module.builder()
                .course(course)
                .title(title)
                .description(description)
                .orderIndex(orderIndex)
                .build();
        Module saved = moduleRepository.save(module);
        course.getModules().add(saved);
        log.info("Создан модуль: id={}, courseId={}", saved.getId(), courseId);
        return saved;
    }

    @Transactional
    public void deleteModule(Long id) {
        Module module = getById(id);
        moduleRepository.delete(module);
        log.info("Удалён модуль: id={}", id);
    }
}
