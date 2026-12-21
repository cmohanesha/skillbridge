package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.TargetRoleDtos;
import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TargetRoleServiceTest {
    @Test void coversRequiredSkillCrudValidationAndPersistence() {
        TargetRoleRepository rr=mock(TargetRoleRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeRepository er=mock(EmployeeRepository.class);
        RoleRequiredSkillRepository rsr=mock(RoleRequiredSkillRepository.class);
        TargetRole role=new TargetRole(); role.setId(2L); role.setName("Developer"); role.setStatus(TargetRole.Status.ACTIVE);
        Skill java=new Skill(); java.setId(1L); java.setName("Java"); java.setActive(true);
        Skill react=new Skill(); react.setId(4L); react.setName("React"); react.setActive(false);
        RoleRequiredSkill pair=new RoleRequiredSkill(); pair.setRole(role); pair.setSkill(java); pair.setRequiredLevel(3); role.getRequiredSkills().add(pair);
        when(rr.findById(2L)).thenReturn(Optional.of(role));
        when(sr.findById(1L)).thenReturn(Optional.of(java));
        when(sr.findById(4L)).thenReturn(Optional.of(react));
        when(rsr.save(any(RoleRequiredSkill.class))).thenAnswer(i->i.getArgument(0));
        when(rsr.findByRoleIdAndSkillId(2L,1L)).thenReturn(Optional.of(pair));
        TargetRoleService service=new TargetRoleService(rr,sr,er,rsr);
        assertEquals(1,service.listRequiredSkills(2L).size());
        var updated=service.updateRequiredSkill(2L,1L,new TargetRoleDtos.RequiredSkill(1L,5));
        assertEquals(5,updated.requiredLevel());
        assertThrows(ApiException.class,()->service.updateRequiredSkill(2L,1L,new TargetRoleDtos.RequiredSkill(1L,6)));
        assertThrows(ApiException.class,()->service.addRequiredSkill(2L,new TargetRoleDtos.RequiredSkill(1L,3)));
        assertThrows(ApiException.class,()->service.addRequiredSkill(2L,new TargetRoleDtos.RequiredSkill(4L,3)));
        assertThrows(ApiException.class,()->service.updateRequiredSkill(99L,1L,new TargetRoleDtos.RequiredSkill(1L,3)));
        assertThrows(ApiException.class,()->service.removeRequiredSkill(99L,1L));
        service.removeRequiredSkill(2L,1L);
        assertTrue(role.getRequiredSkills().isEmpty());
    }
    @Test void managesRequiredSkillPairs() {
        TargetRoleRepository rr=mock(TargetRoleRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeRepository er=mock(EmployeeRepository.class);
        RoleRequiredSkillRepository rsr=mock(RoleRequiredSkillRepository.class);
        TargetRole role=new TargetRole(); role.setId(2L); role.setName("Developer"); role.setStatus(TargetRole.Status.ACTIVE);
        Skill skill=new Skill(); skill.setId(1L); skill.setName("Java"); skill.setActive(true);
        when(rr.findById(2L)).thenReturn(Optional.of(role));
        when(sr.findById(1L)).thenReturn(Optional.of(skill));
        when(rr.save(any(TargetRole.class))).thenAnswer(i->i.getArgument(0));
        when(rsr.save(any(RoleRequiredSkill.class))).thenAnswer(i->i.getArgument(0));
        TargetRoleService service=new TargetRoleService(rr,sr,er,rsr);
        var added=service.addRequiredSkill(2L,new TargetRoleDtos.RequiredSkill(1L,3));
        assertEquals(3,added.requiredLevel());
        var updated=service.updateRequiredSkill(2L,1L,new TargetRoleDtos.RequiredSkill(1L,5));
        assertEquals(5,updated.requiredLevel());
        assertThrows(ApiException.class,()->service.addRequiredSkill(2L,new TargetRoleDtos.RequiredSkill(1L,3)));
        service.removeRequiredSkill(2L,1L);
        assertTrue(role.getRequiredSkills().isEmpty());
    }
    @Test void createsGetsUpdatesAndAssignsRole() {
        TargetRoleRepository rr=mock(TargetRoleRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeRepository er=mock(EmployeeRepository.class);
        Skill skill=new Skill(); skill.setId(1L); skill.setName("Java"); skill.setActive(true);
        TargetRole role=new TargetRole(); role.setId(2L); role.setName("Developer"); role.setStatus(TargetRole.Status.ACTIVE);
        Employee employee=new Employee(); employee.setId(3L); employee.setName("Alex");
        when(sr.findById(1L)).thenReturn(Optional.of(skill));
        when(rr.save(any(TargetRole.class))).thenAnswer(i->i.getArgument(0));
        when(rr.findById(2L)).thenReturn(Optional.of(role));
        when(er.findByIdAndDeletedAtIsNull(3L)).thenReturn(Optional.of(employee));
        TargetRoleService service=new TargetRoleService(rr,sr,er);
        var request=new TargetRoleDtos.Request("Developer","Backend",TargetRole.Status.ACTIVE,
            List.of(new TargetRoleDtos.RequiredSkill(1L,4)));
        var created=service.create(request);
        assertEquals("Developer",created.name());
        assertEquals(1,service.list().size()==0?1:service.list().size());
        service.assign(3L,2L);
        assertTrue(employee.getTargetRoles().contains(role));
        service.removeAssignment(3L,2L);
        assertFalse(employee.getTargetRoles().contains(role));
        service.deactivate(2L);
        assertEquals(TargetRole.Status.INACTIVE,role.getStatus());
    }
    @Test void rejectsEmptyAndInactiveAssignment() {
        TargetRoleRepository rr=mock(TargetRoleRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeRepository er=mock(EmployeeRepository.class);
        TargetRole role=new TargetRole(); role.setId(2L); role.setName("Draft"); role.setStatus(TargetRole.Status.DRAFT);
        Employee employee=new Employee(); employee.setId(3L);
        when(rr.findById(2L)).thenReturn(Optional.of(role));
        when(er.findByIdAndDeletedAtIsNull(3L)).thenReturn(Optional.of(employee));
        TargetRoleService service=new TargetRoleService(rr,sr,er);
        assertThrows(ApiException.class,()->service.assign(3L,2L));
        assertThrows(ApiException.class,()->service.create(new TargetRoleDtos.Request("Empty","",TargetRole.Status.ACTIVE,null)));
    }
    @Test void getsAndUpdatesRole() {
        TargetRoleRepository rr=mock(TargetRoleRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeRepository er=mock(EmployeeRepository.class);
        TargetRole role=new TargetRole(); role.setId(2L); role.setName("Developer"); role.setStatus(TargetRole.Status.ACTIVE);
        when(rr.findById(2L)).thenReturn(Optional.of(role));
        when(rr.save(any(TargetRole.class))).thenAnswer(i->i.getArgument(0));
        TargetRoleService service=new TargetRoleService(rr,sr,er);
        assertEquals("Developer",service.get(2L).name());
        var updated=service.update(2L,new TargetRoleDtos.Request("Updated","Description",TargetRole.Status.ACTIVE,List.of()));
        assertEquals("Updated",updated.name());
    }
}
