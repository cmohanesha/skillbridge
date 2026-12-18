package com.skillbridge.tracker.dto;

import com.skillbridge.tracker.entity.TargetRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public class TargetRoleDtos {
    public record RequiredSkill(@NotNull Long skillId,
                                @NotNull @Min(1) @Max(5) Integer requiredLevel) {}
    public record Request(@NotBlank @Size(min=2,max=100) String name,
                          @Size(max=500) String description,
                          @NotNull TargetRole.Status status,
                          @Valid List<RequiredSkill> requiredSkills) {}
    public record RequiredSkillResponse(Long skillId, String skillName, Integer requiredLevel) {}
    public record Response(Long id, String name, String description, TargetRole.Status status,
                           List<RequiredSkillResponse> requiredSkills) {}
}
