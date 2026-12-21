package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.EmployeeSkillDtos;
import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeSkillServiceTest {
    @Test void rejectsMissingDuplicateInactiveAndInvalidAssignments() {
        EmployeeRepository er=mock(EmployeeRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeSkillRepository esr=mock(EmployeeSkillRepository.class);
        Employee employee=new Employee(); employee.setId(1L);
        Skill inactive=new Skill(); inactive.setId(2L); inactive.setActive(false);
        EmployeeSkill existing=new EmployeeSkill();
        existing.setEmployee(employee); existing.setSkill(inactive); existing.setProficiencyLevel(3);
        when(er.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(employee));
        when(sr.findById(2L)).thenReturn(Optional.of(inactive));
        when(sr.findById(99L)).thenReturn(Optional.empty());
        when(esr.findByEmployeeIdAndSkillId(1L,2L)).thenReturn(Optional.of(existing));
        EmployeeSkillService service=new EmployeeSkillService(er,sr,esr);
        assertThrows(ApiException.class,()->service.assign(1L,new EmployeeSkillDtos.Request(2L,3,LocalDate.now())));
        assertThrows(ApiException.class,()->service.assign(1L,new EmployeeSkillDtos.Request(99L,3,LocalDate.now())));
        assertThrows(ApiException.class,()->service.update(1L,2L,new EmployeeSkillDtos.UpdateRequest(0,LocalDate.now())));
        assertThrows(ApiException.class,()->service.update(1L,99L,new EmployeeSkillDtos.UpdateRequest(3,LocalDate.now())));
        assertThrows(ApiException.class,()->service.remove(1L,99L));
        assertThrows(ApiException.class,()->service.list(99L));
    }
    @Test void assignsUpdatesAndRemovesSkill() {
        EmployeeRepository er=mock(EmployeeRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeSkillRepository esr=mock(EmployeeSkillRepository.class);
        Employee e=new Employee(); e.setId(1L); e.setDeletedAt(null);
        Skill s=new Skill(); s.setId(2L); s.setName("Java"); s.setActive(true);
        EmployeeSkill es=new EmployeeSkill(); es.setEmployee(e); es.setSkill(s); es.setProficiencyLevel(3); es.setAssessmentDate(LocalDate.now());
        when(er.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(e));
        when(sr.findById(2L)).thenReturn(Optional.of(s));
        when(esr.findByEmployeeIdAndSkillId(1L,2L)).thenReturn(Optional.empty(),Optional.of(es));
        when(esr.findByEmployeeId(1L)).thenReturn(List.of(es));
        when(esr.save(any(EmployeeSkill.class))).thenAnswer(invocation -> invocation.getArgument(0));
        EmployeeSkillService service=new EmployeeSkillService(er,sr,esr);
        var response=service.assign(1L,new EmployeeSkillDtos.Request(2L,5,LocalDate.now()));
        assertEquals(5,response.proficiencyLevel());
        var updated=service.update(1L,2L,new EmployeeSkillDtos.UpdateRequest(5,LocalDate.now()));
        assertEquals(5,updated.proficiencyLevel());
        assertEquals(1,service.list(1L).size());
        service.remove(1L,2L);
        verify(esr).delete(es);
    }
    @Test void rejectsBoundaryAndFutureValues() {
        EmployeeRepository er=mock(EmployeeRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeSkillRepository esr=mock(EmployeeSkillRepository.class);
        Employee e=new Employee(); e.setId(1L);
        Skill s=new Skill(); s.setId(2L); s.setActive(true);
        when(er.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(e));
        when(sr.findById(2L)).thenReturn(Optional.of(s));
        EmployeeSkillService service=new EmployeeSkillService(er,sr,esr);
        assertThrows(ApiException.class,()->service.assign(1L,new EmployeeSkillDtos.Request(2L,6,LocalDate.now())));
        assertThrows(ApiException.class,()->service.assign(1L,new EmployeeSkillDtos.Request(2L,3,LocalDate.now().plusDays(1))));
    }
}
