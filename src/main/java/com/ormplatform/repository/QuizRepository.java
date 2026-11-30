package com.ormplatform.repository;

import com.ormplatform.entity.Quiz;
import com.ormplatform.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    Optional<Quiz> findByModule(Module module);
    boolean existsByModule(Module module);
}
