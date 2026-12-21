package com.skillbridge.tracker.config;

import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDate;
import java.util.Set;

@Configuration
public class SampleDataConfig {
    @Bean
    CommandLineRunner sampleData(EmployeeRepository employees,SkillRepository skills,
                                 EmployeeSkillRepository employeeSkills,TargetRoleRepository roles,
                                 LearningResourceRepository resources){
        return args->{
            if(skills.count()>0){
                for(LearningResource resource:resources.findAll()){
                    if(resource.getCourseId()==null||resource.getCourseId().isBlank()){
                        resource.setCourseId("COURSE-"+resource.getId());
                    }
                    resources.save(resource);
                }
                return;
            }
            Skill java=new Skill(); java.setName("Java"); java.setCategory("Technical"); java.setDescription("Java programming"); java.setActive(true);
            Skill spring=new Skill(); spring.setName("Spring Boot"); spring.setCategory("Technical"); spring.setDescription("Spring application development"); spring.setActive(true);
            Skill react=new Skill(); react.setName("React"); react.setCategory("Technical"); react.setDescription("React user interface development"); react.setActive(true);
            java=skills.save(java); spring=skills.save(spring); react=skills.save(react);

            Employee employee=new Employee(); employee.setEmployeeNumber("EMP-001"); employee.setName("Alex Employee"); employee.setDepartment("Engineering"); employee.setStatus(Employee.Status.ACTIVE);
            employee=employees.save(employee);
            EmployeeSkill javaSkill=new EmployeeSkill(); javaSkill.setEmployee(employee); javaSkill.setSkill(java); javaSkill.setProficiencyLevel(3); javaSkill.setAssessmentDate(LocalDate.now()); javaSkill.setAssessedBy("ADMINISTRATOR");
            EmployeeSkill springSkill=new EmployeeSkill(); springSkill.setEmployee(employee); springSkill.setSkill(spring); springSkill.setProficiencyLevel(2); springSkill.setAssessmentDate(LocalDate.now()); springSkill.setAssessedBy("ADMINISTRATOR");
            employeeSkills.save(javaSkill); employeeSkills.save(springSkill);

            TargetRole role=new TargetRole(); role.setName("Backend Developer"); role.setDescription("Backend application developer"); role.setStatus(TargetRole.Status.ACTIVE);
            RoleRequiredSkill javaRole=new RoleRequiredSkill(); javaRole.setRole(role); javaRole.setSkill(java); javaRole.setRequiredLevel(4);
            RoleRequiredSkill springRole=new RoleRequiredSkill(); springRole.setRole(role); springRole.setSkill(spring); springRole.setRequiredLevel(4);
            role.setRequiredSkills(Set.of(javaRole,springRole));
            role=roles.save(role);
            employee.getTargetRoles().add(role); employees.save(employee);

            LearningResource javaCourse=new LearningResource(); javaCourse.setCourseId("JAVA-ADV-001"); javaCourse.setTitle("Advanced Java"); javaCourse.setProvider("Internal Academy"); javaCourse.setUrl("https://example.org/java"); javaCourse.setDescription("Advanced Java course"); javaCourse.setDurationHours(8.0); javaCourse.setActive(true); javaCourse.setSkills(Set.of(java));
            LearningResource springCourse=new LearningResource(); springCourse.setCourseId("SPRING-BOOT-001"); springCourse.setTitle("Spring Boot Fundamentals"); springCourse.setProvider("Internal Academy"); springCourse.setUrl("https://example.org/spring"); springCourse.setDescription("Spring Boot course"); springCourse.setDurationHours(6.0); springCourse.setActive(true); springCourse.setSkills(Set.of(spring));
            resources.save(javaCourse); resources.save(springCourse);
        };
    }
}
