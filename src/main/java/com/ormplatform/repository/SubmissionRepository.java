package com.ormplatform.repository;

import com.ormplatform.entity.Submission;
import com.ormplatform.entity.Assignment;
import com.ormplatform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignment(Assignment assignment);
    List<Submission> findByStudent(User student);
    Optional<Submission> findByAssignmentAndStudent(Assignment assignment, User student);
    boolean existsByAssignmentAndStudent(Assignment assignment, User student);
}
