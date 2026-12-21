package com.skillbridge.tracker.repository;
import com.skillbridge.tracker.entity.LearningResource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface LearningResourceRepository extends JpaRepository<LearningResource, Long> {
    Optional<LearningResource> findByCourseId(String courseId);
}
