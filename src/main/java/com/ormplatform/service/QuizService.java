package com.ormplatform.service;

import com.ormplatform.entity.Module;
import com.ormplatform.entity.Quiz;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.exception.DuplicateQuizException;
import com.ormplatform.repository.ModuleRepository;
import com.ormplatform.repository.QuizRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class QuizService {

    private static final Logger log = LoggerFactory.getLogger(QuizService.class);

    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;

    public QuizService(QuizRepository quizRepository, ModuleRepository moduleRepository) {
        this.quizRepository = quizRepository;
        this.moduleRepository = moduleRepository;
    }

    public Quiz getById(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Тест не найден: id=" + id));
    }

    public Quiz getByModule(Long moduleId) {
        return quizRepository.findByModule(moduleRepository.findById(moduleId)
                .orElseThrow(() -> new EntityNotFoundException("Модуль не найден: id=" + moduleId)))
                .orElseThrow(() -> new EntityNotFoundException("Тест для модуля не найден: moduleId=" + moduleId));
    }

    @Transactional
    public Quiz createQuiz(Long moduleId, String title, Integer timeLimitMinutes) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new EntityNotFoundException("Модуль не найден: id=" + moduleId));
        if (quizRepository.existsByModule(module)) {
            throw new DuplicateQuizException("Тест для модуля уже существует: moduleId=" + moduleId);
        }
        Quiz quiz = Quiz.builder()
                .module(module)
                .title(title)
                .timeLimitMinutes(timeLimitMinutes)
                .build();
        Quiz saved = quizRepository.save(quiz);
        log.info("Создан тест: id={}, moduleId={}", saved.getId(), moduleId);
        return saved;
    }

    @Transactional
    public void deleteQuiz(Long id) {
        Quiz quiz = getById(id);
        quizRepository.delete(quiz);
        log.info("Удалён тест: id={}", id);
    }
}
