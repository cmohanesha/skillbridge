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
        progress=service.updateProgress(1L,3L,new LearningDtos.ProgressUpdate("COMPLETED"));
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
