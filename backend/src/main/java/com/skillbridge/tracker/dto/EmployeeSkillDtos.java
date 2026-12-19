package com.skillbridge.tracker.dto;

import com.skillbridge.tracker.entity.EmployeeSkill;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class EmployeeSkillDtos {
    public record Request(@NotNull Long skillId,
                          @NotNull @Min(1) @Max(5) Integer proficiencyLevel,
                          @PastOrPresent LocalDate assessmentDate) {}
    public record UpdateRequest(@NotNull @Min(1) @Max(5) Integer proficiencyLevel,
                                @PastOrPresent LocalDate assessmentDate) {}
    public record Response(Long employeeId, Long skillId, String skillName, Integer proficiencyLevel,
                           LocalDate assessmentDate, String assessedBy) {
        public static Response from(EmployeeSkill es) {
            return new Response(es.getEmployee().getId(), es.getSkill().getId(), es.getSkill().getName(),
                es.getProficiencyLevel(), es.getAssessmentDate(), es.getAssessedBy());
        }
    }
}
