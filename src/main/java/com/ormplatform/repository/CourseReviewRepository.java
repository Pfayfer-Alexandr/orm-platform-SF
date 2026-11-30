package com.ormplatform.repository;

import com.ormplatform.entity.CourseReview;
import com.ormplatform.entity.Course;
import com.ormplatform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    List<CourseReview> findByCourse(Course course);
    List<CourseReview> findByStudent(User student);
    boolean existsByCourseAndStudent(Course course, User student);
}
