package com.ormplatform.service;

import com.ormplatform.entity.AnswerOption;
import com.ormplatform.entity.Question;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.AnswerOptionRepository;
import com.ormplatform.repository.QuestionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AnswerOptionService {

    private static final Logger log = LoggerFactory.getLogger(AnswerOptionService.class);

    private final AnswerOptionRepository answerOptionRepository;
    private final QuestionRepository questionRepository;

    public AnswerOptionService(AnswerOptionRepository answerOptionRepository,
                               QuestionRepository questionRepository) {
        this.answerOptionRepository = answerOptionRepository;
        this.questionRepository = questionRepository;
    }

    @Transactional
    public AnswerOption createAnswerOption(Long questionId, String text, boolean isCorrect) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new EntityNotFoundException("Вопрос не найден: id=" + questionId));
        AnswerOption answerOption = new AnswerOption(question, text, isCorrect);
        AnswerOption saved = answerOptionRepository.save(answerOption);
        log.info("Создан вариант ответа: id={}, questionId={}", saved.getId(), questionId);
        return saved;
    }
}
