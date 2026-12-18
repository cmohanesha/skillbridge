package com.skillbridge.tracker.dto;

import com.skillbridge.tracker.entity.Skill;
import jakarta.validation.constraints.*;

public class SkillDtos {
    public record Request(@NotBlank @Size(min=2,max=100) String name,
                          @NotBlank @Size(min=2,max=100) String category,
                          @Size(max=500) String description,
                          @NotNull Boolean active) {}
    public record Response(Long id, String name, String category, String description, boolean active) {
        public static Response from(Skill s) {
            return new Response(s.getId(), s.getName(), s.getCategory(), s.getDescription(), s.isActive());
        }
    }
}
