package com.ormplatform.service;

import com.ormplatform.entity.Question;
import com.ormplatform.entity.Quiz;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.QuestionRepository;
import com.ormplatform.repository.QuizRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class QuestionService {

    private static final Logger log = LoggerFactory.getLogger(QuestionService.class);

    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;

    public QuestionService(QuestionRepository questionRepository, QuizRepository quizRepository) {
        this.questionRepository = questionRepository;
        this.quizRepository = quizRepository;
    }

    public Question getById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Вопрос не найден: id=" + id));
    }

    public List<Question> getByQuiz(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Тест не найден: id=" + quizId));
        return questionRepository.findByQuiz(quiz);
    }

    @Transactional
    public Question createQuestion(Long quizId, String text, Question.QuestionType type) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Тест не найден: id=" + quizId));
        Question question = Question.builder()
                .quiz(quiz)
                .text(text)
                .type(type)
                .build();
        Question saved = questionRepository.save(question);
        log.info("Создан вопрос: id={}, quizId={}", saved.getId(), quizId);
        return saved;
    }

    @Transactional
    public void deleteQuestion(Long id) {
        Question question = getById(id);
        questionRepository.delete(question);
        log.info("Удалён вопрос: id={}", id);
    }
}

