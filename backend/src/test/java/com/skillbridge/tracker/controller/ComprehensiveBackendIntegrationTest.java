package com.skillbridge.tracker.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.time.LocalDate;
import java.util.HashSet;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ComprehensiveBackendIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired EmployeeRepository employees;
    @Autowired SkillRepository skills;
    @Autowired EmployeeSkillRepository employeeSkills;
    @Autowired TargetRoleRepository roles;
    @Autowired RoleRequiredSkillRepository roleSkills;
    @Autowired LearningResourceRepository resources;
    @Autowired EmployeeLearningProgressRepository progress;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach void clean() {
        progress.deleteAll();
        resources.deleteAll();
        roleSkills.deleteAll();
        employeeSkills.deleteAll();
        for (Employee employee : employees.findAll()) {
            employee.setTargetRoles(new HashSet<>());
            employee.setCurrentRole(null);
            employees.save(employee);
        }
        roles.deleteAll();
        employees.deleteAll();
        skills.deleteAll();
    }

    @Test void employeeCrudAndValidation() throws Exception {
        com.skillbridge.tracker.entity.TargetRole currentRole=new com.skillbridge.tracker.entity.TargetRole();
        currentRole.setName("Developer");
        currentRole.setDescription("Backend developer");
        currentRole.setStatus(com.skillbridge.tracker.entity.TargetRole.Status.ACTIVE);
        currentRole=roles.save(currentRole);
        MvcResult employeeCreate=mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .content("{\"employeeNumber\":\"EMP-1\",\"name\":\"Alex\",\"department\":\"IT\",\"status\":\"ACTIVE\",\"currentRoleId\":"+currentRole.getId()+"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Alex"))
                .andExpect(jsonPath("$.currentRoleId").value(currentRole.getId()))
                .andExpect(jsonPath("$.currentRoleName").value("Developer")).andReturn();
        long employeeId=mapper.readTree(employeeCreate.getResponse().getContentAsString()).get("id").longValue();
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM employee_target_roles WHERE employee_id = ? AND role_id = ?",
                Integer.class, employeeId, currentRole.getId()));

        com.skillbridge.tracker.entity.TargetRole nextRole=new com.skillbridge.tracker.entity.TargetRole();
        nextRole.setName("Analyst");
        nextRole.setDescription("Data analyst");
        nextRole.setStatus(com.skillbridge.tracker.entity.TargetRole.Status.ACTIVE);
        nextRole=roles.save(nextRole);
        mvc.perform(put("/api/employees/"+employeeId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"employeeNumber\":\"EMP-1\",\"name\":\"Alex\",\"department\":\"IT\",\"status\":\"ACTIVE\",\"currentRoleId\":"+nextRole.getId()+"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.currentRoleId").value(nextRole.getId()));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM employee_target_roles WHERE employee_id = ? AND role_id = ?",
                Integer.class, employeeId, currentRole.getId()));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM employee_target_roles WHERE employee_id = ? AND role_id = ?",
                Integer.class, employeeId, nextRole.getId()));
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .content("{\"employeeNumber\":\"\",\"name\":\"\",\"department\":\"\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors").isArray());
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .content("{\"employeeNumber\":\"EMP-1\",\"name\":\"Alex 2\",\"department\":\"IT\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/employees")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
        MvcResult create= mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .content("{\"employeeNumber\":\"EMP-2\",\"name\":\"Taylor\",\"department\":\"HR\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isCreated()).andReturn();
        long id=mapper.readTree(create.getResponse().getContentAsString()).get("id").longValue();
        mvc.perform(put("/api/employees/"+id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"employeeNumber\":\"EMP-2\",\"name\":\"Taylor Updated\",\"department\":\"Finance\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Taylor Updated"));
        mvc.perform(delete("/api/employees/"+id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/employees/"+id)).andExpect(status().isNotFound());
        mvc.perform(get("/api/employees/999999")).andExpect(status().isNotFound());
    }

    @Test void skillCrudInvalidAndBoundaryRequests() throws Exception {
        mvc.perform(post("/api/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Java\",\"category\":\"Technical\",\"description\":\"Java\",\"active\":true}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Java"));
        mvc.perform(post("/api/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Java\",\"category\":\"Technical\",\"description\":\"\",\"active\":true}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"category\":\"\",\"description\":\"\",\"active\":true}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"J\",\"category\":\"Technical\",\"description\":\"\",\"active\":true}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/skills")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        MvcResult result=mvc.perform(post("/api/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"React\",\"category\":\"Technical\",\"description\":\"UI\",\"active\":true}"))
                .andExpect(status().isCreated()).andReturn();
        long id=mapper.readTree(result.getResponse().getContentAsString()).get("id").longValue();
        mvc.perform(put("/api/skills/"+id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"React\",\"category\":\"Frontend\",\"description\":\"Updated\",\"active\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.category").value("Frontend"));
        mvc.perform(delete("/api/skills/"+id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/skills/999999")).andExpect(status().isNotFound());
    }

    @Test void employeeSkillValidationAndBoundaries() throws Exception {
        Employee employee=new Employee(); employee.setEmployeeNumber("EMP-S"); employee.setName("Skill Employee"); employee.setDepartment("IT"); employee.setStatus(Employee.Status.ACTIVE);
        employee=employees.save(employee);
        Skill skill=new Skill(); skill.setName("Java"); skill.setCategory("Technical"); skill.setDescription("Java"); skill.setActive(true);
        skill=skills.save(skill);
        mvc.perform(post("/api/employees/"+employee.getId()+"/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"skillId\":"+skill.getId()+",\"proficiencyLevel\":1,\"assessmentDate\":\""+LocalDate.now()+"\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.proficiencyLevel").value(1));
        mvc.perform(post("/api/employees/"+employee.getId()+"/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"skillId\":"+skill.getId()+",\"proficiencyLevel\":2,\"assessmentDate\":\""+LocalDate.now()+"\"}"))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/employees/"+employee.getId()+"/skills/"+skill.getId()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"proficiencyLevel\":5,\"assessmentDate\":\""+LocalDate.now()+"\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.proficiencyLevel").value(5));
        mvc.perform(post("/api/employees/"+employee.getId()+"/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"skillId\":"+skill.getId()+",\"proficiencyLevel\":0,\"assessmentDate\":\""+LocalDate.now()+"\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/employees/"+employee.getId()+"/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"skillId\":"+skill.getId()+",\"proficiencyLevel\":6,\"assessmentDate\":\""+LocalDate.now()+"\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/employees/"+employee.getId()+"/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"skillId\":"+skill.getId()+",\"proficiencyLevel\":3,\"assessmentDate\":\"2099-01-01\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/employees/"+employee.getId()+"/skills")).andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mvc.perform(delete("/api/employees/"+employee.getId()+"/skills/"+skill.getId()))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/employees/999999/skills").contentType(MediaType.APPLICATION_JSON)
                .content("{\"skillId\":"+skill.getId()+",\"proficiencyLevel\":3,\"assessmentDate\":\""+LocalDate.now()+"\"}"))
                .andExpect(status().isNotFound());
    }

    @Test void targetRoleCrudAssignmentAndInvalidCases() throws Exception {
        Skill skill=new Skill(); skill.setName("Java"); skill.setCategory("Technical"); skill.setDescription("Java"); skill.setActive(true); skill=skills.save(skill);
        mvc.perform(post("/api/target-roles").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Developer\",\"description\":\"Backend\",\"status\":\"ACTIVE\",\"requiredSkills\":[{\"skillId\":"+skill.getId()+",\"requiredLevel\":4}]}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Developer"));
        mvc.perform(post("/api/target-roles").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Developer\",\"description\":\"Duplicate\",\"status\":\"ACTIVE\",\"requiredSkills\":[]}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/target-roles").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"description\":\"\",\"status\":\"ACTIVE\",\"requiredSkills\":[]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/target-roles").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Empty\",\"description\":\"Incomplete\",\"status\":\"ACTIVE\",\"requiredSkills\":[]}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/target-roles")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/api/target-roles/999999")).andExpect(status().isNotFound());
    }

    @Test void skillGapReadinessAndBoundaryCalculations() throws Exception {
        Employee employee=new Employee(); employee.setEmployeeNumber("EMP-G"); employee.setName("Gap Employee"); employee.setDepartment("IT"); employee.setStatus(Employee.Status.ACTIVE); employee=employees.save(employee);
        Skill java=new Skill(); java.setName("Java"); java.setCategory("Technical"); java.setActive(true); java=skills.save(java);
        EmployeeSkill assessment=new EmployeeSkill(); assessment.setEmployee(employee); assessment.setSkill(java); assessment.setProficiencyLevel(4); assessment.setAssessmentDate(LocalDate.now()); assessment.setAssessedBy("ADMINISTRATOR"); employeeSkills.save(assessment);
        TargetRole role=new TargetRole(); role.setName("Backend"); role.setDescription("Backend"); role.setStatus(TargetRole.Status.ACTIVE); role=roles.save(role);
        RoleRequiredSkill required=new RoleRequiredSkill(); required.setRole(role); required.setSkill(java); required.setRequiredLevel(4); roleSkills.save(required); role.getRequiredSkills().add(required); employee.getTargetRoles().add(role); employees.save(employee);
        mvc.perform(get("/api/employees/"+employee.getId()+"/gap-analysis"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].readinessPercentage").value(100))
                .andExpect(jsonPath("$[0].gaps[0].state").value("MET"));
        TargetRole independentRole=new TargetRole();
        independentRole.setName("Independent Role");
        independentRole.setDescription("Not assigned to employee");
        independentRole.setStatus(TargetRole.Status.ACTIVE);
        independentRole=roles.save(independentRole);
        RoleRequiredSkill independentRequirement=new RoleRequiredSkill();
        independentRequirement.setRole(independentRole);
        independentRequirement.setSkill(java);
        independentRequirement.setRequiredLevel(4);
        roleSkills.save(independentRequirement);
        mvc.perform(get("/api/employees/"+employee.getId()+"/gap-analysis").param("roleId",independentRole.getId().toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].readinessPercentage").value(100));
        mvc.perform(get("/api/employees/"+employee.getId()+"/gap-analysis").param("roleId","999999"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/employees/999999/gap-analysis")).andExpect(status().isNotFound());
    }

    @Test void learningResourceRecommendationAndProgress() throws Exception {
        Employee employee=new Employee(); employee.setEmployeeNumber("EMP-L"); employee.setName("Learning Employee"); employee.setDepartment("IT"); employee.setStatus(Employee.Status.ACTIVE); employee=employees.save(employee);
        Skill java=new Skill(); java.setName("Java"); java.setCategory("Technical"); java.setActive(true); java=skills.save(java);
        TargetRole role=new TargetRole(); role.setName("Developer"); role.setDescription("Developer"); role.setStatus(TargetRole.Status.ACTIVE); role=roles.save(role);
        RoleRequiredSkill required=new RoleRequiredSkill(); required.setRole(role); required.setSkill(java); required.setRequiredLevel(5); roleSkills.save(required); role.getRequiredSkills().add(required); employee.getTargetRoles().add(role); employees.save(employee);
        mvc.perform(post("/api/learning-resources").contentType(MediaType.APPLICATION_JSON)
                .content("{\"courseId\":\"JAVA-ADV-TEST\",\"title\":\"Advanced Java\",\"provider\":\"Academy\",\"url\":\"https://example.org/java\",\"description\":\"Java course\",\"durationHours\":8,\"active\":true,\"skillIds\":["+java.getId()+"]}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.title").value("Advanced Java"));
        mvc.perform(post("/api/learning-resources").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\",\"provider\":\"\",\"url\":\"\",\"description\":\"\",\"active\":true,\"skillIds\":[]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/employees/"+employee.getId()+"/learning-recommendations"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        MvcResult resource=mvc.perform(get("/api/learning-resources")).andExpect(status().isOk()).andReturn();
        JsonNode resourcesNode=mapper.readTree(resource.getResponse().getContentAsString());
        long resourceId=resourcesNode.get(0).get("id").longValue();
        mvc.perform(post("/api/employees/"+employee.getId()+"/learning-progress").contentType(MediaType.APPLICATION_JSON)
                .content("{\"resourceId\":"+resourceId+"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("NOT_STARTED"));
        mvc.perform(post("/api/employees/"+employee.getId()+"/learning-progress").contentType(MediaType.APPLICATION_JSON)
                .content("{\"resourceId\":"+resourceId+"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/employees/"+employee.getId()+"/learning-progress/"+resourceId+"/start"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        mvc.perform(post("/api/employees/"+employee.getId()+"/learning-progress/"+resourceId+"/complete"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("COMPLETED"));
        mvc.perform(get("/api/employees/"+employee.getId()+"/learning-progress/summary"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.completionPercentage").value(100));
        mvc.perform(put("/api/employees/"+employee.getId()+"/learning-progress/"+resourceId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"INVALID\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test void dashboardAndInvalidRequestBoundaries() throws Exception {
        mvc.perform(get("/api/dashboard/readiness").param("minimumPercentage","0").param("maximumPercentage","100"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/api/dashboard/readiness").param("minimumPercentage","101"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/dashboard/readiness").param("minimumPercentage","80").param("maximumPercentage","20"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/skills").contentType(MediaType.APPLICATION_JSON).content("{invalid"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/skills/-1")).andExpect(status().isNotFound());
    }
}
