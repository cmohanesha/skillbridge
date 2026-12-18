package com.skillbridge.tracker.repository;
import com.skillbridge.tracker.entity.TargetRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TargetRoleRepository extends JpaRepository<TargetRole, Long> {
    Optional<TargetRole> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
