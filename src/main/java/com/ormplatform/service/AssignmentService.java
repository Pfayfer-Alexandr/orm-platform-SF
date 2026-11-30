package com.ormplatform.service;

import com.ormplatform.entity.Assignment;
import com.ormplatform.entity.Lesson;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.AssignmentRepository;
import com.ormplatform.repository.LessonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AssignmentService {

    private static final Logger log = LoggerFactory.getLogger(AssignmentService.class);

    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;

    public AssignmentService(AssignmentRepository assignmentRepository, LessonRepository lessonRepository) {
        this.assignmentRepository = assignmentRepository;
        this.lessonRepository = lessonRepository;
    }

    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    public Assignment getById(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Задание не найдено: id=" + id));
    }

    @Transactional
    public Assignment createAssignment(Long lessonId, String title, String description,
                                     LocalDateTime dueDate, Integer maxScore) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Урок не найден: id=" + lessonId));
        Assignment assignment = Assignment.builder()
                .lesson(lesson)
                .title(title)
                .description(description)
                .dueDate(dueDate)
                .maxScore(maxScore)
                .build();
        Assignment saved = assignmentRepository.save(assignment);
        lesson.getAssignments().add(saved);
        log.info("Создано задание: id={}, title={}, lessonId={}", saved.getId(), saved.getTitle(), lessonId);
        return saved;
    }

    @Transactional
    public void deleteAssignment(Long id) {
        Assignment assignment = getById(id);
        assignmentRepository.delete(assignment);
        log.info("Удалено задание: id={}", id);
    }
}
