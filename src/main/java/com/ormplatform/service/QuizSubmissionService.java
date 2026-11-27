package com.ormplatform.service;

import com.ormplatform.entity.Quiz;
import com.ormplatform.entity.QuizSubmission;
import com.ormplatform.entity.User;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.QuizRepository;
import com.ormplatform.repository.QuizSubmissionRepository;
import com.ormplatform.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class QuizSubmissionService {

    private static final Logger log = LoggerFactory.getLogger(QuizSubmissionService.class);

    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;

    public QuizSubmissionService(QuizSubmissionRepository quizSubmissionRepository, QuizRepository quizRepository,
                                 UserRepository userRepository) {
        this.quizSubmissionRepository = quizSubmissionRepository;
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public QuizSubmission submit(Long quizId, Long studentId, Integer score) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Тест не найден: id=" + quizId));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Студент не найден: id=" + studentId));

        QuizSubmission submission = QuizSubmission.builder()
                .quiz(quiz)
                .student(student)
                .takenAt(LocalDateTime.now())
                .score(score)
                .passed(score != null && score >= 60)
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
