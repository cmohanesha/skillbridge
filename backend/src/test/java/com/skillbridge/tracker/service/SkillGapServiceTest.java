package com.skillbridge.tracker.service;

import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.repository.EmployeeRepository;
import com.skillbridge.tracker.repository.EmployeeSkillRepository;
import com.skillbridge.tracker.repository.TargetRoleRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SkillGapServiceTest {
    @Test
    void calculatesMissingAndMetAndExceededReadiness() {
        EmployeeRepository employees=mock(EmployeeRepository.class);
        EmployeeSkillRepository employeeSkills=mock(EmployeeSkillRepository.class);
        TargetRoleRepository roles=mock(TargetRoleRepository.class);
        Employee employee=new Employee(); employee.setId(1L); employee.setName("Test"); employee.setEmployeeNumber("EMP"); employee.setDepartment("IT");
        TargetRole role=new TargetRole(); role.setId(2L); role.setName("Developer");
        Skill java=new Skill(); java.setId(10L); java.setName("Java");
        RoleRequiredSkill req=new RoleRequiredSkill(); req.setRole(role); req.setSkill(java); req.setRequiredLevel(4);
        role.setRequiredSkills(Set.of(req)); employee.setTargetRoles(Set.of(role));
        EmployeeSkill assessment=new EmployeeSkill(); assessment.setEmployee(employee); assessment.setSkill(java); assessment.setProficiencyLevel(4);
        when(employees.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(employee));
        when(employeeSkills.findByEmployeeIdAndSkillId(1L,10L)).thenReturn(Optional.of(assessment));
        when(roles.findById(2L)).thenReturn(Optional.of(role));
        var result=new SkillGapService(employees,employeeSkills,roles).analyze(1L,2L).get(0);
        assertEquals(100,result.readinessPercentage());
        assertEquals("MET",result.gaps().get(0).state());
    }

    @Test
    void missingSkillAndEmptyRoleBoundary() {
        EmployeeRepository employees=mock(EmployeeRepository.class);
        EmployeeSkillRepository employeeSkills=mock(EmployeeSkillRepository.class);
        TargetRoleRepository roles=mock(TargetRoleRepository.class);
        Employee employee=new Employee(); employee.setId(1L);
        TargetRole missingRole=new TargetRole(); missingRole.setId(2L); missingRole.setName("Role");
        Skill java=new Skill(); java.setId(10L); java.setName("Java");
        RoleRequiredSkill req=new RoleRequiredSkill(); req.setRole(missingRole); req.setSkill(java); req.setRequiredLevel(5);
        missingRole.setRequiredSkills(Set.of(req)); employee.setTargetRoles(Set.of(missingRole));
        when(employees.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(employee));
        when(employeeSkills.findByEmployeeIdAndSkillId(1L,10L)).thenReturn(Optional.empty());
        when(roles.findById(2L)).thenReturn(Optional.of(missingRole));
        var result=new SkillGapService(employees,employeeSkills,roles).analyze(1L,2L).get(0);
        assertEquals(0,result.readinessPercentage());
        assertEquals("MISSING",result.gaps().get(0).state());

        TargetRole empty=new TargetRole(); empty.setId(3L); empty.setName("Empty"); empty.setRequiredSkills(Set.of());
        employee.setTargetRoles(Set.of(empty));
        when(roles.findById(3L)).thenReturn(Optional.of(empty));
        var emptyResult=new SkillGapService(employees,employeeSkills,roles).analyze(1L,3L).get(0);
        assertTrue(emptyResult.incomplete());
    }
}
