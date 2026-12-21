package com.skillbridge.tracker.repository;
import com.skillbridge.tracker.entity.RoleRequiredSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface RoleRequiredSkillRepository extends JpaRepository<RoleRequiredSkill, Long> {
    Optional<RoleRequiredSkill> findByRoleIdAndSkillId(Long roleId,Long skillId);
    java.util.List<RoleRequiredSkill> findByRoleId(Long roleId);
}
