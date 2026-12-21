package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.LearningDtos;
import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LearningServiceTest {
    @Test void coversResourceCrudRecommendationAndLifecycleBranches() {
        LearningResourceRepository lr=mock(LearningResourceRepository.class);
        EmployeeRepository er=mock(EmployeeRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeSkillRepository esr=mock(EmployeeSkillRepository.class);
        EmployeeLearningProgressRepository pr=mock(EmployeeLearningProgressRepository.class);
        Employee employee=new Employee(); employee.setId(1L);
        Skill java=new Skill(); java.setId(2L); java.setName("Java"); java.setActive(true);
        LearningResource resource=new LearningResource(); resource.setId(3L); resource.setCourseId("JAVA-1"); resource.setTitle("Java"); resource.setProvider("Academy"); resource.setActive(true); resource.setSkills(Set.of(java));
        TargetRole role=new TargetRole(); role.setId(4L); role.setName("Developer");
        RoleRequiredSkill required=new RoleRequiredSkill(); required.setRole(role); required.setSkill(java); required.setRequiredLevel(4); role.setRequiredSkills(Set.of(required));
        employee.setTargetRoles(Set.of(role));
        EmployeeSkill assessment=new EmployeeSkill(); assessment.setProficiencyLevel(2);
        when(er.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(employee));
        when(lr.findById(3L)).thenReturn(Optional.of(resource));
        when(lr.findByCourseId("JAVA-1")).thenReturn(Optional.of(resource));
        when(lr.findAll()).thenReturn(List.of(resource));
        when(lr.save(any(LearningResource.class))).thenAnswer(i->i.getArgument(0));
        when(sr.findById(2L)).thenReturn(Optional.of(java));
        when(esr.findByEmployeeIdAndSkillId(1L,2L)).thenReturn(Optional.of(assessment));
        LearningService service=new LearningService(lr,er,sr,esr,pr);
        assertEquals("Java",service.getResource(3L).title());
        assertEquals(1,service.recommendations(1L,null).size());
        assertThrows(ApiException.class,()->service.getResource(99L));
        assertThrows(ApiException.class,()->service.updateResource(99L,new LearningDtos.ResourceRequest("JAVA-1","Java","Academy","https://example.org","Description",1.0,true,List.of(2L))));
        assertThrows(ApiException.class,()->service.createResource(new LearningDtos.ResourceRequest(" ","Java","Academy","",null,-1.0,true,List.of(2L))));
        EmployeeLearningProgress progress=new EmployeeLearningProgress(); progress.setEmployee(employee); progress.setResource(resource); progress.setStatus(EmployeeLearningProgress.Status.NOT_STARTED);
        when(pr.findByEmployeeIdAndResourceId(1L,3L)).thenReturn(Optional.of(progress));
        when(pr.save(any(EmployeeLearningProgress.class))).thenAnswer(i->i.getArgument(0));
        assertEquals("IN_PROGRESS",service.startLearning(1L,3L).status());
        assertEquals("IN_PROGRESS",service.startLearning(1L,3L).status());
        assertEquals("COMPLETED",service.completeLearning(1L,3L).status());
        assertEquals("COMPLETED",service.completeLearning(1L,3L).status());
        assertThrows(ApiException.class,()->service.updateProgress(1L,3L,new LearningDtos.ProgressUpdate("CANCELED")));
    }
    @Test void updatesAndDeletesResourcesAndCalculatesCompletion() {
        LearningResourceRepository lr=mock(LearningResourceRepository.class);
        EmployeeRepository er=mock(EmployeeRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeLearningProgressRepository pr=mock(EmployeeLearningProgressRepository.class);
        Skill skill=new Skill(); skill.setId(2L); skill.setName("Java");
        LearningResource resource=new LearningResource(); resource.setId(3L); resource.setCourseId("JAVA-1");
        resource.setTitle("Java"); resource.setProvider("Academy"); resource.setActive(true); resource.setSkills(Set.of(skill));
        when(lr.findById(3L)).thenReturn(Optional.of(resource));
        when(lr.findByCourseId("JAVA-1")).thenReturn(Optional.of(resource));
        when(lr.save(any(LearningResource.class))).thenAnswer(i->i.getArgument(0));
        when(sr.findById(2L)).thenReturn(Optional.of(skill));
        LearningService service=new LearningService(lr,er,sr,mock(EmployeeSkillRepository.class),pr);
        var updated=service.updateResource(3L,new LearningDtos.ResourceRequest("JAVA-1","Advanced Java","Academy","https://example.org/java","Description",8.0,true,List.of(2L)));
        assertEquals("JAVA-1",updated.courseId());
        Employee employee=new Employee(); employee.setId(1L);
        EmployeeLearningProgress completed=new EmployeeLearningProgress(); completed.setEmployee(employee); completed.setResource(resource); completed.setStatus(EmployeeLearningProgress.Status.COMPLETED);
        EmployeeLearningProgress inProgress=new EmployeeLearningProgress(); inProgress.setEmployee(employee); inProgress.setResource(resource); inProgress.setStatus(EmployeeLearningProgress.Status.IN_PROGRESS);
        when(er.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(employee));
        when(pr.findByEmployeeId(1L)).thenReturn(List.of(completed,inProgress));
        var summary=service.progressSummary(1L);
        assertEquals(50,summary.completionPercentage());
        when(pr.findAll()).thenReturn(List.of(completed,inProgress));
        service.deleteResource(3L);
        assertFalse(resource.isActive());
    }
    @Test void createsResourcesRecommendationsAndProgress() {
        LearningResourceRepository lr=mock(LearningResourceRepository.class);
        EmployeeRepository er=mock(EmployeeRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeSkillRepository esr=mock(EmployeeSkillRepository.class);
        EmployeeLearningProgressRepository pr=mock(EmployeeLearningProgressRepository.class);
        Employee employee=new Employee(); employee.setId(1L);
        Skill skill=new Skill(); skill.setId(2L); skill.setName("Java"); skill.setActive(true);
        LearningResource resource=new LearningResource(); resource.setId(3L); resource.setTitle("Java Course"); resource.setProvider("Academy"); resource.setUrl("https://example.org/java"); resource.setActive(true); resource.setSkills(Set.of(skill));
        when(er.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(employee));
        when(sr.findById(2L)).thenReturn(Optional.of(skill));
        when(lr.save(any(LearningResource.class))).thenAnswer(i->i.getArgument(0));
        when(lr.findAll()).thenReturn(List.of(resource));
        when(lr.findById(3L)).thenReturn(Optional.of(resource));
        LearningService service=new LearningService(lr,er,sr,esr,pr);
        var created=service.createResource(new LearningDtos.ResourceRequest("Java Course","Academy","https://example.org/java","Description",true,List.of(2L)));
        assertEquals("Java Course",created.title());
        assertEquals(1,service.listResources().size());
        when(pr.findByEmployeeIdAndResourceId(1L,3L)).thenReturn(Optional.empty());
        EmployeeLearningProgress saved=new EmployeeLearningProgress();
        saved.setEmployee(employee); saved.setResource(resource);
        when(pr.save(any(EmployeeLearningProgress.class))).thenAnswer(i->{
            EmployeeLearningProgress p=i.getArgument(0);
            saved.setStatus(p.getStatus()); saved.setStartedAt(p.getStartedAt()); saved.setCompletedAt(p.getCompletedAt()); saved.setUpdatedAt(p.getUpdatedAt());
            return saved;
        });
        var progress=service.createProgress(1L,new LearningDtos.ProgressCreate(3L));
        assertEquals("NOT_STARTED",progress.status());
        when(pr.findByEmployeeIdAndResourceId(1L,3L)).thenReturn(Optional.of(saved));
        progress=service.startLearning(1L,3L);
        assertEquals("IN_PROGRESS",progress.status());
        progress=service.completeLearning(1L,3L);
        assertEquals("COMPLETED",progress.status());
    }
    @Test void rejectsMissingResourceAndDuplicateSkillMapping() {
        LearningResourceRepository lr=mock(LearningResourceRepository.class);
        EmployeeRepository er=mock(EmployeeRepository.class);
        SkillRepository sr=mock(SkillRepository.class);
        EmployeeSkillRepository esr=mock(EmployeeSkillRepository.class);
        EmployeeLearningProgressRepository pr=mock(EmployeeLearningProgressRepository.class);
        LearningService service=new LearningService(lr,er,sr,esr,pr);
        assertThrows(ApiException.class,()->service.createProgress(1L,new LearningDtos.ProgressCreate(99L)));
        assertThrows(ApiException.class,()->service.createResource(new LearningDtos.ResourceRequest("Course","Academy","https://example.org",null,true,List.of(1L,1L))));
    }
    @Test void rejectsInvalidProgressStatusAndMissingEmployee() {
        LearningResourceRepository lr=mock(LearningResourceRepository.class);
        EmployeeRepository er=mock(EmployeeRepository.class);
        EmployeeLearningProgressRepository pr=mock(EmployeeLearningProgressRepository.class);
        LearningService service=new LearningService(lr,er,mock(SkillRepository.class),mock(EmployeeSkillRepository.class),pr);
        assertThrows(ApiException.class,()->service.progressList(99L));
        when(er.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(new Employee()));
        LearningResource resource=new LearningResource(); resource.setId(3L); resource.setTitle("Course");
        EmployeeLearningProgress progress=new EmployeeLearningProgress(); progress.setEmployee(new Employee()); progress.setResource(resource);
        when(pr.findByEmployeeIdAndResourceId(1L,3L)).thenReturn(Optional.of(progress));
        assertThrows(ApiException.class,()->service.updateProgress(1L,3L,new LearningDtos.ProgressUpdate("INVALID")));
    }
}
