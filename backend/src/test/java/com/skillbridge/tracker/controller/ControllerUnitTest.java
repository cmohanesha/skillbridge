package com.skillbridge.tracker.controller;

import com.skillbridge.tracker.dto.*;
import com.skillbridge.tracker.entity.TargetRole;
import com.skillbridge.tracker.service.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ControllerUnitTest {
    @Test void employeeControllerDelegatesCrud() {
        EmployeeService service=mock(EmployeeService.class);
        EmployeeController controller=new EmployeeController(service);
        when(service.list(0,20)).thenReturn(org.springframework.data.domain.Page.empty());
        assertTrue(controller.list(0,20).getContent().isEmpty());
        controller.get(1L);
        controller.create(new EmployeeDtos.CreateRequest("EMP-1","Alex","IT",com.skillbridge.tracker.entity.Employee.Status.ACTIVE,null));
        controller.update(1L,new EmployeeDtos.UpdateRequest("EMP-1","Alex","IT",com.skillbridge.tracker.entity.Employee.Status.ACTIVE,null));
        controller.delete(1L);
    }
    @Test void skillAndEmployeeSkillControllersDelegate() {
        SkillService skillService=mock(SkillService.class);
        when(skillService.list(null)).thenReturn(List.of());
        SkillController skillController=new SkillController(skillService);
        assertTrue(skillController.list(null).isEmpty());
        skillController.get(1L);
        skillController.create(new SkillDtos.Request("Java","Technical","",true));
        skillController.update(1L,new SkillDtos.Request("Java","Technical","",true));
        skillController.delete(1L);

        EmployeeSkillService employeeSkillService=mock(EmployeeSkillService.class);
        when(employeeSkillService.list(1L)).thenReturn(List.of());
        EmployeeSkillController esController=new EmployeeSkillController(employeeSkillService);
        assertTrue(esController.list(1L).isEmpty());
        esController.assign(1L,new EmployeeSkillDtos.Request(2L,3,java.time.LocalDate.now()));
        esController.remove(1L,2L);
    }
    @Test void targetRoleGapAndLearningControllersDelegate() {
        TargetRoleService roleService=mock(TargetRoleService.class);
        TargetRoleController roleController=new TargetRoleController(roleService);
        when(roleService.list()).thenReturn(List.of());
        assertTrue(roleController.list().isEmpty());
        roleController.get(1L);
        roleController.create(new TargetRoleDtos.Request("Role","",TargetRole.Status.ACTIVE,List.of()));
        roleController.update(1L,new TargetRoleDtos.Request("Role","",TargetRole.Status.ACTIVE,List.of()));
        roleController.deactivate(1L);
        roleController.requiredSkills(1L);
        roleController.addRequiredSkill(1L,new TargetRoleDtos.RequiredSkill(2L,3));
        roleController.updateRequiredSkill(1L,2L,new TargetRoleDtos.RequiredSkill(2L,5));
        roleController.removeRequiredSkill(1L,2L);
        roleController.assign(1L,2L);
        roleController.remove(1L,2L);

        SkillGapService gapService=mock(SkillGapService.class);
        when(gapService.analyze(1L,null)).thenReturn(List.of());
        GapAnalysisController gapController=new GapAnalysisController(gapService);
        assertTrue(gapController.analyze(1L,null).isEmpty());

        LearningService learningService=mock(LearningService.class);
        LearningController learningController=new LearningController(learningService);
        when(learningService.listResources()).thenReturn(List.of());
        assertTrue(learningController.resources().isEmpty());
        learningController.resource(1L);
        learningController.create(new LearningDtos.ResourceRequest("Course","Academy","https://example.org","Description",true,List.of(1L)));
        learningController.update(1L,new LearningDtos.ResourceRequest("Course","Academy","https://example.org","Description",true,List.of(1L)));
        learningController.delete(1L);
        learningController.recommendations(1L,null);
        learningController.progress(1L);
        learningController.progressSummary(1L);
        learningController.createProgress(1L,new LearningDtos.ProgressCreate(2L));
        learningController.updateProgress(1L,2L,new LearningDtos.ProgressUpdate("COMPLETED"));
        learningController.startLearning(1L,2L);
        learningController.completeLearning(1L,2L);
    }
    @Test void dashboardControllerValidatesAndDelegates() {
        DashboardService dashboardService=mock(DashboardService.class);
        when(dashboardService.rows(null,null,null,null)).thenReturn(List.of());
        DashboardController controller=new DashboardController(dashboardService);
        assertTrue(controller.readiness(null,null,null,null).isEmpty());
        assertThrows(com.skillbridge.tracker.exception.ApiException.class,
            ()->controller.readiness(null,101,null,null));
    }
}
