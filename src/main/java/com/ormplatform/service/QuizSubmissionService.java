package com.ormplatform.service;

import com.ormplatform.entity.AnswerOption;
import com.ormplatform.entity.Question;
import com.ormplatform.entity.Quiz;
import com.ormplatform.entity.QuizSubmission;
import com.ormplatform.entity.User;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.exception.InvalidQuizAnswerException;
import com.ormplatform.repository.AnswerOptionRepository;
import com.ormplatform.repository.QuestionRepository;
import com.ormplatform.repository.QuizRepository;
import com.ormplatform.repository.QuizSubmissionRepository;
import com.ormplatform.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class QuizSubmissionService {

    private static final Logger log = LoggerFactory.getLogger(QuizSubmissionService.class);

    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;

    public QuizSubmissionService(QuizSubmissionRepository quizSubmissionRepository, QuizRepository quizRepository,
                                 UserRepository userRepository, QuestionRepository questionRepository,
                                 AnswerOptionRepository answerOptionRepository) {
        this.quizSubmissionRepository = quizSubmissionRepository;
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.answerOptionRepository = answerOptionRepository;
    }

    @Transactional
    public QuizSubmission submit(Long quizId, Long studentId, Map<Long, List<Long>> answers) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Тест не найден: id=" + quizId));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Студент не найден: id=" + studentId));

        List<Question> questions = questionRepository.findByQuiz(quiz);
        if (questions == null || questions.isEmpty()) {
            throw new InvalidQuizAnswerException("Тест не содержит вопросов");
        }

        if (answers == null) {
            throw new InvalidQuizAnswerException("Ответы не переданы");
        }

        int totalQuestions = questions.size();
        int correctCount = 0;

        for (Question question : questions) {
            List<Long> selectedOptionIds = answers.get(question.getId());
            if (selectedOptionIds == null || selectedOptionIds.isEmpty()) {
                throw new InvalidQuizAnswerException("Ответ на вопрос id=" + question.getId() + " обязателен");
            }

            List<AnswerOption> options = answerOptionRepository.findByQuestion(question);
            long correctOptionsCount = options.stream().filter(AnswerOption::isCorrect).count();

            List<Long> correctOptionIds = options.stream()
                    .filter(AnswerOption::isCorrect)
                    .map(AnswerOption::getId)
                    .toList();

            for (Long optionId : selectedOptionIds) {
                boolean exists = options.stream().anyMatch(o -> o.getId().equals(optionId));
                if (!exists) {
                    throw new InvalidQuizAnswerException("Вариант ответа id=" + optionId + " не принадлежит вопросу id=" + question.getId());
                }
            }

            boolean isQuestionCorrect;
            if (question.getType() == Question.QuestionType.SINGLE_CHOICE) {
                if (selectedOptionIds.size() != 1) {
                    throw new InvalidQuizAnswerException("Для вопроса SINGLE_CHOICE должен быть выбран ровно один вариант");
                }
                isQuestionCorrect = correctOptionIds.contains(selectedOptionIds.get(0));
            } else {
                List<Long> sortedSelected = selectedOptionIds.stream().distinct().sorted().toList();
                List<Long> sortedCorrect = correctOptionIds.stream().sorted().toList();
                isQuestionCorrect = sortedSelected.equals(sortedCorrect);
            }

            if (isQuestionCorrect) {
                correctCount++;
            }
        }

        int score = (int) Math.round((double) correctCount / totalQuestions * 100);

        QuizSubmission submission = QuizSubmission.builder()
                .quiz(quiz)
                .student(student)
                .takenAt(LocalDateTime.now())
                .score(score)
                .passed(score >= 60)
                .build();
        QuizSubmission saved = quizSubmissionRepository.save(submission);
        log.info("Пройден тест: id={}, quizId={}, studentId={}, score={}", saved.getId(), quizId, studentId, score);
        return saved;
    }

    public List<QuizSubmission> getByQuiz(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Тест не найден: id=" + quizId));
        return quizSubmissionRepository.findByQuiz(quiz);
    }

    public List<QuizSubmission> getByStudent(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Студент не найден: id=" + studentId));
        return quizSubmissionRepository.findByStudent(student);
    }
}


