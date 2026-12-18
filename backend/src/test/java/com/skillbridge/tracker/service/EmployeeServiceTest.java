package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.EmployeeDtos;
import com.skillbridge.tracker.entity.Employee;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeServiceTest {
    @Test
    void createsAndSoftDeletesEmployee() {
        EmployeeRepository repository=mock(EmployeeRepository.class);
        when(repository.existsByEmployeeNumberAndDeletedAtIsNull("EMP-100")).thenReturn(false);
        Employee saved=new Employee(); saved.setId(1L); saved.setEmployeeNumber("EMP-100"); saved.setName("Test Employee"); saved.setDepartment("IT");
        when(repository.save(any(Employee.class))).thenReturn(saved);
        EmployeeService service=new EmployeeService(repository);
        var response=service.create(new EmployeeDtos.CreateRequest("EMP-100","Test Employee","IT",Employee.Status.ACTIVE));
        assertEquals("EMP-100",response.employeeNumber());

        when(repository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(saved));
        service.softDelete(1L);
        assertNotNull(saved.getDeletedAt());
    }

    @Test
    void rejectsDuplicateEmployeeNumber() {
        EmployeeRepository repository=mock(EmployeeRepository.class);
        when(repository.existsByEmployeeNumberAndDeletedAtIsNull("EMP-100")).thenReturn(true);
        EmployeeService service=new EmployeeService(repository);
        assertThrows(ApiException.class,()->service.create(new EmployeeDtos.CreateRequest("EMP-100","Test","IT",Employee.Status.ACTIVE)));
    }
    @Test void listsGetsAndUpdatesEmployee() {
        EmployeeRepository repository=mock(EmployeeRepository.class);
        Employee saved=new Employee(); saved.setId(1L); saved.setEmployeeNumber("EMP-100"); saved.setName("Test"); saved.setDepartment("IT"); saved.setStatus(Employee.Status.ACTIVE);
        when(repository.findByDeletedAtIsNull(any(Pageable.class))).thenReturn(Page.empty());
        when(repository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(saved));
        when(repository.save(any(Employee.class))).thenReturn(saved);
        EmployeeService service=new EmployeeService(repository);
        assertTrue(service.list(0,20).getContent().isEmpty());
        assertEquals("Test",service.get(1L).name());
        var updated=service.update(1L,new EmployeeDtos.UpdateRequest("EMP-100","Updated","HR",Employee.Status.ACTIVE));
        assertEquals("Updated",updated.name());
    }
}
