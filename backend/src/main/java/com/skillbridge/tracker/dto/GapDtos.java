package com.skillbridge.tracker.dto;

import java.time.LocalDateTime;
import java.util.List;

public class GapDtos {
    public record GapItem(Long skillId, String skillName, Integer requiredLevel, Integer currentLevel,
                          Integer gap, String state, LocalDateTime calculationDate) {}
    public record RoleGap(Long employeeId, Long roleId, String roleName, Integer readinessPercentage,
                          boolean incomplete, List<GapItem> gaps) {}
}
