package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.EmployeeDtos;
import com.skillbridge.tracker.entity.Employee;
import com.skillbridge.tracker.entity.TargetRole;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.EmployeeRepository;
import com.skillbridge.tracker.repository.TargetRoleRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeServiceTest {
    @Test void validatesCurrentRoleAndUpdateConflicts() {
        EmployeeRepository repository=mock(EmployeeRepository.class);
        TargetRoleRepository roles=mock(TargetRoleRepository.class);
        Employee employee=new Employee(); employee.setId(1L); employee.setEmployeeNumber("EMP-1"); employee.setName("Alex"); employee.setDepartment("IT"); employee.setStatus(Employee.Status.ACTIVE);
        TargetRole active=new TargetRole(); active.setId(2L); active.setName("Developer"); active.setStatus(TargetRole.Status.ACTIVE);
        TargetRole inactive=new TargetRole(); inactive.setId(3L); inactive.setStatus(TargetRole.Status.INACTIVE);
        when(repository.save(any(Employee.class))).thenAnswer(i->i.getArgument(0));
        when(repository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(employee));
        when(repository.existsByEmployeeNumberAndDeletedAtIsNull("EMP-2")).thenReturn(true);
        when(roles.findById(2L)).thenReturn(Optional.of(active));
        when(roles.findById(3L)).thenReturn(Optional.of(inactive));
        when(roles.findById(99L)).thenReturn(Optional.empty());
        EmployeeService service=new EmployeeService(repository,roles);
        var created=service.create(new EmployeeDtos.CreateRequest("EMP-1","Alex","IT",Employee.Status.ACTIVE,2L));
        assertEquals("Developer",created.currentRoleName());
        verify(repository).save(argThat(candidate->candidate.getTargetRoles().contains(active)));
        assertThrows(ApiException.class,()->service.create(new EmployeeDtos.CreateRequest("EMP-2","Alex","IT",Employee.Status.ACTIVE,null)));
        assertThrows(ApiException.class,()->service.update(1L,new EmployeeDtos.UpdateRequest("EMP-2","Alex","IT",Employee.Status.ACTIVE,null)));
        assertThrows(ApiException.class,()->service.update(1L,new EmployeeDtos.UpdateRequest("EMP-1","Alex","IT",Employee.Status.ACTIVE,3L)));
        assertThrows(ApiException.class,()->service.update(1L,new EmployeeDtos.UpdateRequest("EMP-1","Alex","IT",Employee.Status.ACTIVE,99L)));
        assertThrows(ApiException.class,()->service.get(99L));
        assertThrows(ApiException.class,()->service.softDelete(99L));
    }
    @Test
    void createsAndSoftDeletesEmployee() {
        EmployeeRepository repository=mock(EmployeeRepository.class);
        TargetRoleRepository roles=mock(TargetRoleRepository.class);
        when(repository.existsByEmployeeNumberAndDeletedAtIsNull("EMP-100")).thenReturn(false);
        Employee saved=new Employee(); saved.setId(1L); saved.setEmployeeNumber("EMP-100"); saved.setName("Test Employee"); saved.setDepartment("IT");
        when(repository.save(any(Employee.class))).thenReturn(saved);
        EmployeeService service=new EmployeeService(repository,roles);
        var response=service.create(new EmployeeDtos.CreateRequest("EMP-100","Test Employee","IT",Employee.Status.ACTIVE,null));
        assertEquals("EMP-100",response.employeeNumber());

        when(repository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(saved));
        service.softDelete(1L);
        assertNotNull(saved.getDeletedAt());
    }

    @Test
    void rejectsDuplicateEmployeeNumber() {
        EmployeeRepository repository=mock(EmployeeRepository.class);
        TargetRoleRepository roles=mock(TargetRoleRepository.class);
        when(repository.existsByEmployeeNumberAndDeletedAtIsNull("EMP-100")).thenReturn(true);
        EmployeeService service=new EmployeeService(repository,roles);
        assertThrows(ApiException.class,()->service.create(new EmployeeDtos.CreateRequest("EMP-100","Test","IT",Employee.Status.ACTIVE,null)));
    }

    @Test
    void updateSynchronizesCurrentRoleAndPreservesOtherAssignments() {
        EmployeeRepository repository=mock(EmployeeRepository.class);
        TargetRoleRepository roles=mock(TargetRoleRepository.class);
        TargetRole previous=new TargetRole(); previous.setId(1L); previous.setStatus(TargetRole.Status.ACTIVE);
        TargetRole selected=new TargetRole(); selected.setId(2L); selected.setStatus(TargetRole.Status.ACTIVE);
        TargetRole unrelated=new TargetRole(); unrelated.setId(3L); unrelated.setStatus(TargetRole.Status.ACTIVE);
        Employee employee=new Employee(); employee.setId(10L); employee.setEmployeeNumber("EMP-10");
        employee.setName("Alex"); employee.setDepartment("IT"); employee.setStatus(Employee.Status.ACTIVE);
        employee.setCurrentRole(previous);
        employee.getTargetRoles().add(previous);
        employee.getTargetRoles().add(unrelated);
        when(repository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(employee));
        when(repository.save(any(Employee.class))).thenAnswer(invocation->invocation.getArgument(0));
        when(roles.findById(2L)).thenReturn(Optional.of(selected));
        EmployeeService service=new EmployeeService(repository,roles);

        service.update(10L,new EmployeeDtos.UpdateRequest("EMP-10","Alex","IT",Employee.Status.ACTIVE,2L));

        assertFalse(employee.getTargetRoles().contains(previous));
        assertTrue(employee.getTargetRoles().contains(selected));
        assertTrue(employee.getTargetRoles().contains(unrelated));

        service.update(10L,new EmployeeDtos.UpdateRequest("EMP-10","Alex","IT",Employee.Status.ACTIVE,null));

        assertNull(employee.getCurrentRole());
        assertFalse(employee.getTargetRoles().contains(selected));
        assertTrue(employee.getTargetRoles().contains(unrelated));
    }

    @Test void listsGetsAndUpdatesEmployee() {
        EmployeeRepository repository=mock(EmployeeRepository.class);
        TargetRoleRepository roles=mock(TargetRoleRepository.class);
        Employee saved=new Employee(); saved.setId(1L); saved.setEmployeeNumber("EMP-100"); saved.setName("Test"); saved.setDepartment("IT"); saved.setStatus(Employee.Status.ACTIVE);
        when(repository.findByDeletedAtIsNull(any(Pageable.class))).thenReturn(Page.empty());
        when(repository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(saved));
        when(repository.save(any(Employee.class))).thenReturn(saved);
        EmployeeService service=new EmployeeService(repository,roles);
        assertTrue(service.list(0,20).getContent().isEmpty());
        assertEquals("Test",service.get(1L).name());
        var updated=service.update(1L,new EmployeeDtos.UpdateRequest("EMP-100","Updated","HR",Employee.Status.ACTIVE,null));
        assertEquals("Updated",updated.name());
    }
}
