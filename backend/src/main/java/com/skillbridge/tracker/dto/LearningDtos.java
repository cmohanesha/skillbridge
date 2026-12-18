package com.skillbridge.tracker.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public class LearningDtos {
    public record ResourceRequest(@NotBlank @Size(min=2,max=150) String title,
                                  @NotBlank @Size(min=2,max=100) String provider,
                                  @NotBlank @Size(max=2048) String url,
                                  @Size(max=1000) String description,
                                  @NotNull Boolean active,
                                  @NotEmpty List<@NotNull Long> skillIds) {}
    public record ResourceResponse(Long id, String title, String provider, String url,
                                   String description, boolean active, List<Long> skillIds) {}
    public record ProgressCreate(@NotNull Long resourceId) {}
    public record ProgressUpdate(@NotNull String status) {}
    public record ProgressResponse(Long employeeId, Long resourceId, String status,
                                   LocalDateTime startedAt, LocalDateTime completedAt, LocalDateTime updatedAt) {}
    public record Recommendation(Long employeeId, Long skillId, String skillName, Integer gapMagnitude,
                                 Integer priority, ResourceResponse resource, String progressStatus) {}
}
