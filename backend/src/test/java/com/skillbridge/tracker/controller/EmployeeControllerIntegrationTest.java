package com.skillbridge.tracker.controller;

import com.skillbridge.tracker.entity.Employee;
import com.skillbridge.tracker.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeControllerIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired EmployeeRepository repository;
    @BeforeEach void clean(){repository.deleteAll();}
    @Test void createsAndRejectsInvalidEmployee() throws Exception {
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
            .content("{\"employeeNumber\":\"EMP-200\",\"name\":\"Integration User\",\"department\":\"IT\",\"status\":\"ACTIVE\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.employeeNumber").value("EMP-200"));
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
            .content("{\"employeeNumber\":\"\",\"name\":\"\",\"department\":\"\",\"status\":\"ACTIVE\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test void employeeOptionsAreSortedAndExcludeSoftDeletedEmployees() throws Exception {
        Employee taylor=new Employee();
        taylor.setEmployeeNumber("EMP-202");
        taylor.setName("Taylor");
        taylor.setDepartment("IT");
        Employee alex=new Employee();
        alex.setEmployeeNumber("EMP-201");
        alex.setName("Alex");
        alex.setDepartment("IT");
        Employee deleted=new Employee();
        deleted.setEmployeeNumber("EMP-203");
        deleted.setName("Deleted");
        deleted.setDepartment("IT");
        deleted.setDeletedAt(LocalDateTime.now());
        repository.saveAll(List.of(taylor,alex,deleted));

        mvc.perform(get("/api/employees/options"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isNotEmpty())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].name").value("Alex"))
            .andExpect(jsonPath("$[0].employeeNumber").value("EMP-201"))
            .andExpect(jsonPath("$[1].name").value("Taylor"));
    }
}
