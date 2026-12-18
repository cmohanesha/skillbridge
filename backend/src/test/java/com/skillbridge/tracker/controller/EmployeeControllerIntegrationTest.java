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
}
