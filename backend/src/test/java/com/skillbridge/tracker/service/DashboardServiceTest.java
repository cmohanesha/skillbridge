package com.skillbridge.tracker.service;

import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.dto.GapDtos;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DashboardServiceTest {
    @Test void filtersRoleSkillAndLearningCounts() {
        EmployeeRepository er=mock(EmployeeRepository.class);
        Employee employee=new Employee(); employee.setId(1L); employee.setName("Alex");
        TargetRole role=new TargetRole(); role.setId(2L); role.setName("Developer");
        Skill skill=new Skill(); skill.setId(3L); skill.setName("Java");
        RoleRequiredSkill required=new RoleRequiredSkill(); required.setRole(role); required.setSkill(skill); required.setRequiredLevel(4);
        role.setRequiredSkills(Set.of(required)); employee.setTargetRoles(Set.of(role));
        when(er.findAll()).thenReturn(List.of(employee));
        EmployeeLearningProgressRepository pr=mock(EmployeeLearningProgressRepository.class);
        LearningResource resource=new LearningResource(); resource.setId(4L);
        EmployeeLearningProgress completed=new EmployeeLearningProgress(); completed.setResource(resource); completed.setStatus(EmployeeLearningProgress.Status.COMPLETED);
        EmployeeLearningProgress progress=new EmployeeLearningProgress(); progress.setResource(resource); progress.setStatus(EmployeeLearningProgress.Status.IN_PROGRESS);
        when(pr.findByEmployeeId(1L)).thenReturn(List.of(completed,progress));
        SkillGapService gap=mock(SkillGapService.class);
        GapDtos.GapItem item=new GapDtos.GapItem(3L,"Java",4,2,2,"SHORTFALL",java.time.LocalDateTime.now());
        GapDtos.RoleGap row=new GapDtos.RoleGap(1L,2L,"Developer",50,false,List.of(item));
        when(gap.analyze(1L,2L)).thenReturn(List.of(row));
        DashboardService service=new DashboardService(er,mock(EmployeeSkillRepository.class),pr,gap);
        assertEquals(1,service.rows(2L,50,50,3L).size());
        assertTrue(service.rows(99L,0,100,null).isEmpty());
        assertThrows(ApiException.class,()->service.rows(null,-1,100,null));
        assertThrows(ApiException.class,()->service.rows(null,0,101,null));
    }
    @Test void appliesDefaultReadinessRange() {
        EmployeeRepository er=mock(EmployeeRepository.class);
        when(er.findAll()).thenReturn(List.of());
        DashboardService service=new DashboardService(er,mock(EmployeeSkillRepository.class),
            mock(EmployeeLearningProgressRepository.class),mock(SkillGapService.class));
        assertTrue(service.rows(null,null,null,null).isEmpty());
        assertTrue(service.rows(null,0,100,null).isEmpty());
    }
    @Test void rejectsReversedPercentageRange() {
        EmployeeRepository er=mock(EmployeeRepository.class);
        EmployeeSkillRepository esr=mock(EmployeeSkillRepository.class);
        EmployeeLearningProgressRepository pr=mock(EmployeeLearningProgressRepository.class);
        SkillGapService gap=mock(SkillGapService.class);
        DashboardService service=new DashboardService(er,esr,pr,gap);
        assertThrows(ApiException.class,()->service.rows(null,90,10,null));
    }
    @Test void returnsEmptyRowsForNoEmployees() {
        EmployeeRepository er=mock(EmployeeRepository.class);
        when(er.findAll()).thenReturn(List.of());
        DashboardService service=new DashboardService(er,mock(EmployeeSkillRepository.class),
            mock(EmployeeLearningProgressRepository.class),mock(SkillGapService.class));
        assertTrue(service.rows(null,null,null,null).isEmpty());
    }
    @Test void returnsFilteredDashboardRow() {
        EmployeeRepository er=mock(EmployeeRepository.class);
        Employee employee=new Employee(); employee.setId(1L); employee.setName("Alex");
        TargetRole role=new TargetRole(); role.setId(2L); role.setName("Developer");
        employee.setTargetRoles(Set.of(role));
        when(er.findAll()).thenReturn(List.of(employee));
        EmployeeLearningProgressRepository pr=mock(EmployeeLearningProgressRepository.class);
        when(pr.findByEmployeeId(1L)).thenReturn(List.of());
        SkillGapService gap=mock(SkillGapService.class);
        com.skillbridge.tracker.dto.GapDtos.GapItem item=new com.skillbridge.tracker.dto.GapDtos.GapItem(3L,"Java",4,2,2,"SHORTFALL",java.time.LocalDateTime.now());
        com.skillbridge.tracker.dto.GapDtos.RoleGap roleGap=new com.skillbridge.tracker.dto.GapDtos.RoleGap(1L,2L,"Developer",50,false,List.of(item));
        when(gap.analyze(1L,2L)).thenReturn(List.of(roleGap));
        DashboardService service=new DashboardService(er,mock(EmployeeSkillRepository.class),pr,gap);
        var rows=service.rows(null,0,100,null);
        assertEquals(1,rows.size());
        assertEquals(50,rows.get(0).readinessPercentage());
    }
}
