package com.skillbridge.tracker.repository;
import com.skillbridge.tracker.entity.EmployeeLearningProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EmployeeLearningProgressRepository extends JpaRepository<EmployeeLearningProgress, Long> {
    List<EmployeeLearningProgress> findByEmployeeId(Long employeeId);
    Optional<EmployeeLearningProgress> findByEmployeeIdAndResourceId(Long employeeId, Long resourceId);
}
