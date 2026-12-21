package com.skillbridge.tracker.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public class LearningDtos {
    public record ResourceRequest(@Size(max=100) String courseId,
                                  @NotBlank @Size(min=2,max=150) String title,
                                  @NotBlank @Size(min=2,max=100) String provider,
                                  @Size(max=2048) String url,
                                  @Size(max=1000) String description,
                                  @DecimalMin("0.0") Double durationHours,
                                  @NotNull Boolean active,
                                  @NotEmpty List<@NotNull Long> skillIds) {
        public ResourceRequest(String title,String provider,String url,String description,Boolean active,List<Long> skillIds) {
            this("LEGACY-"+title.replaceAll("[^A-Za-z0-9]","-").toUpperCase(),title,provider,url,description,null,active,skillIds);
        }
    }
    public record ResourceResponse(Long id, String courseId, String title, String provider, String url,
                                   String description, Double durationHours, boolean active, List<Long> skillIds) {
        public ResourceResponse(Long id,String title,String provider,String url,String description,boolean active,List<Long> skillIds) {
            this(id,null,title,provider,url,description,null,active,skillIds);
        }
    }
    public record ProgressCreate(@NotNull Long resourceId) {}
    public record ProgressUpdate(@NotNull String status) {}
    public record ProgressResponse(Long employeeId, Long resourceId, String status,
                                   LocalDateTime startedAt, LocalDateTime completedAt, LocalDateTime updatedAt) {}
    public record ProgressSummary(List<ProgressResponse> progress, Integer completionPercentage,
                                  Integer trackedResourceCount, Integer completedResourceCount) {}
    public record Recommendation(Long employeeId, Long skillId, String skillName, Integer gapMagnitude,
                                 Integer priority, ResourceResponse resource, String progressStatus) {}
}
