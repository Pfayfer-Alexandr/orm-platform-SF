package com.ormplatform.service;

import com.ormplatform.entity.Assignment;
import com.ormplatform.entity.Submission;
import com.ormplatform.entity.User;
import com.ormplatform.exception.DuplicateSubmissionException;
import com.ormplatform.exception.EntityNotFoundException;
import com.ormplatform.repository.AssignmentRepository;
import com.ormplatform.repository.SubmissionRepository;
import com.ormplatform.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SubmissionService {

    private static final Logger log = LoggerFactory.getLogger(SubmissionService.class);

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    public SubmissionService(SubmissionRepository submissionRepository, AssignmentRepository assignmentRepository,
                             UserRepository userRepository) {
        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Submission submit(Long assignmentId, Long studentId, String content) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new EntityNotFoundException("Задание не найдено: id=" + assignmentId));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Студент не найден: id=" + studentId));

        if (submissionRepository.existsByAssignmentAndStudent(assignment, student)) {
            throw new DuplicateSubmissionException("Решение уже отправлено: assignmentId=" + assignmentId + ", studentId=" + studentId);
        }

        Submission submission = Submission.builder()
                .assignment(assignment)
                .student(student)
                .submittedAt(LocalDateTime.now())
                .content(content)
                .status(Submission.SubmissionStatus.SUBMITTED)
                .build();
        Submission saved = submissionRepository.save(submission);
        log.info("Создано решение: id={}, assignmentId={}, studentId={}", saved.getId(), assignmentId, studentId);
        return saved;
    }

    @Transactional
    public Submission grade(Long submissionId, Integer score, String feedback) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new EntityNotFoundException("Решение не найдено: id=" + submissionId));
        submission.setScore(score);
        submission.setFeedback(feedback);
        submission.setStatus(Submission.SubmissionStatus.GRADED);
        Submission saved = submissionRepository.save(submission);
        log.info("Решение оценено: id={}, score={}", saved.getId(), score);
        return saved;
    }

    public List<Submission> getByAssignment(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new EntityNotFoundException("Задание не найдено: id=" + assignmentId));
        return submissionRepository.findByAssignment(assignment);
    }

    public List<Submission> getByStudent(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Студент не найден: id=" + studentId));
        return submissionRepository.findByStudent(student);
    }
}
