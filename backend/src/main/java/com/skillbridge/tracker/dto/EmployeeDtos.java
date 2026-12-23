package com.skillbridge.tracker.dto;

import com.skillbridge.tracker.entity.Employee;
import jakarta.validation.constraints.*;

public class EmployeeDtos {
    public record Option(Long id, String employeeNumber, String name) {
        public static Option from(Employee employee) {
            return new Option(employee.getId(), employee.getEmployeeNumber(), employee.getName());
        }
    }

    public record CreateRequest(
        @NotBlank @Size(min=1,max=50) String employeeNumber,
        @NotBlank @Size(min=2,max=120) String name,
        @NotBlank @Size(min=2,max=100) String department,
        Employee.Status status,
        Long currentRoleId) {}
    public record UpdateRequest(
        @NotBlank @Size(min=1,max=50) String employeeNumber,
        @NotBlank @Size(min=2,max=120) String name,
        @NotBlank @Size(min=2,max=100) String department,
        @NotNull Employee.Status status,
        Long currentRoleId) {}
    public record Response(Long id, String employeeNumber, String name, String department,
                           Employee.Status status, boolean deleted,
                           Long currentRoleId, String currentRoleName) {
        public static Response from(Employee e) {
            return new Response(e.getId(), e.getEmployeeNumber(), e.getName(), e.getDepartment(),
                e.getStatus(), e.getDeletedAt()!=null,
                e.getCurrentRole()==null ? null : e.getCurrentRole().getId(),
                e.getCurrentRole()==null ? null : e.getCurrentRole().getName());
        }
    }
}
