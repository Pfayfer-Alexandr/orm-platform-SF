package com.ormplatform.service;

import com.ormplatform.entity.Lesson;
import com.ormplatform.entity.Module;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.LessonRepository;
import com.ormplatform.repository.ModuleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LessonService {

    private static final Logger log = LoggerFactory.getLogger(LessonService.class);

    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;

    public LessonService(LessonRepository lessonRepository, ModuleRepository moduleRepository) {
        this.lessonRepository = lessonRepository;
        this.moduleRepository = moduleRepository;
    }

    public Lesson getById(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Урок не найден: id=" + id));
    }

    @Transactional
    public Lesson createLesson(Long moduleId, String title, String content, String videoUrl, Integer orderIndex) {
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
        log.info("Создан урок: id={}, moduleId={}", saved.getId(), moduleId);
        return saved;
    }

    @Transactional
    public void deleteLesson(Long id) {
        Lesson lesson = getById(id);
        lessonRepository.delete(lesson);
        log.info("Удалён урок: id={}", id);
    }
}
