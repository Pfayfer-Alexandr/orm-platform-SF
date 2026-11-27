package com.ormplatform.repository;

import com.ormplatform.entity.Module;
import com.ormplatform.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ModuleRepository extends JpaRepository<Module, Long> {
    List<Module> findByCourseOrderByOrderIndexAsc(Course course);
    Optional<Module> findByCourseAndOrderIndex(Course course, Integer orderIndex);
}
