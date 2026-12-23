package com.skillbridge.tracker.repository;

import com.skillbridge.tracker.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmployeeNumberAndDeletedAtIsNull(String employeeNumber);
    Optional<Employee> findByIdAndDeletedAtIsNull(Long id);
    Page<Employee> findByDeletedAtIsNull(Pageable pageable);
    List<Employee> findByDeletedAtIsNullOrderByNameAsc();
    boolean existsByEmployeeNumberAndDeletedAtIsNull(String employeeNumber);
}
