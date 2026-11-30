package com.ormplatform.repository;

import com.ormplatform.entity.Course;
import com.ormplatform.entity.Category;
import com.ormplatform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByCategory(Category category);
    List<Course> findByTeacher(User teacher);
    List<Course> findByTitleContainingIgnoreCase(String title);

    @Query("SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.modules m LEFT JOIN FETCH c.tags WHERE c.id = :id")
    Optional<Course> findWithModulesAndLessons(@Param("id") Long id);

    @Query("SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.modules m LEFT JOIN FETCH m.quiz WHERE c.id = :id")
    Optional<Course> findWithFullStructure(@Param("id") Long id);
}
