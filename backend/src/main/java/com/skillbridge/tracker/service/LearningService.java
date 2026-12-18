package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.LearningDtos.*;
import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class LearningService {
    private final LearningResourceRepository resources;
    private final EmployeeRepository employees;
    private final SkillRepository skills;
    private final EmployeeSkillRepository employeeSkills;
    private final EmployeeLearningProgressRepository progressRepository;
    public LearningService(LearningResourceRepository resources,EmployeeRepository employees,SkillRepository skills,
                           EmployeeSkillRepository employeeSkills,EmployeeLearningProgressRepository progressRepository){
        this.resources=resources; this.employees=employees; this.skills=skills;
        this.employeeSkills=employeeSkills; this.progressRepository=progressRepository;
    }
    @Transactional(readOnly=true)
    public List<ResourceResponse> listResources(){return resources.findAll().stream().map(this::toResource).toList();}
    @Transactional
    public ResourceResponse createResource(ResourceRequest request){
        LearningResource resource=new LearningResource();
        resource.setTitle(request.title()); resource.setProvider(request.provider()); resource.setUrl(request.url());
        resource.setDescription(request.description()); resource.setActive(request.active()!=null&&request.active());
        Set<Long> seen=new HashSet<>();
        for(Long skillId:request.skillIds()){
            if(!seen.add(skillId)) throw new ApiException(HttpStatus.CONFLICT,"Duplicate skill mapping");
            Skill skill=skills.findById(skillId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Skill not found"));
            resource.getSkills().add(skill);
        }
        return toResource(resources.save(resource));
    }
    @Transactional(readOnly=true)
    public List<Recommendation> recommendations(Long employeeId,Long roleId){
        Employee employee=employees.findByIdAndDeletedAtIsNull(employeeId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        List<TargetRole> roles=roleId==null?new ArrayList<>(employee.getTargetRoles()):
            employee.getTargetRoles().stream().filter(r->r.getId().equals(roleId)).toList();
        List<Recommendation> recommendations=new ArrayList<>();
        for(TargetRole role:roles){
            for(RoleRequiredSkill required:role.getRequiredSkills()){
                EmployeeSkill current=employeeSkills.findByEmployeeIdAndSkillId(employeeId,required.getSkill().getId()).orElse(null);
                int currentLevel=current==null?0:current.getProficiencyLevel();
                int gap=Math.max(0,required.getRequiredLevel()-currentLevel);
                if(gap==0) continue;
                for(LearningResource resource:resources.findAll()){
                    if(!resource.isActive()||!resource.getSkills().contains(required.getSkill())) continue;
                    EmployeeLearningProgress progress=progressRepository.findByEmployeeIdAndResourceId(employeeId,resource.getId()).orElse(null);
                    String status=progress==null?"NOT_STARTED":progress.getStatus().name();
                    recommendations.add(new Recommendation(employeeId,required.getSkill().getId(),required.getSkill().getName(),
                        gap, gap, toResource(resource),status));
                }
            }
        }
        recommendations.sort(Comparator.comparingInt(Recommendation::gapMagnitude).reversed());
        return recommendations;
    }
    public List<ProgressResponse> progressList(Long employeeId){
        employees.findByIdAndDeletedAtIsNull(employeeId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        return progressRepository.findByEmployeeId(employeeId).stream().map(this::toProgress).toList();
    }
    @Transactional
    public ProgressResponse createProgress(Long employeeId,ProgressCreate request){
        Employee employee=employees.findByIdAndDeletedAtIsNull(employeeId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        LearningResource resource=resources.findById(request.resourceId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Learning resource not found"));
        if(progressRepository.findByEmployeeIdAndResourceId(employeeId,request.resourceId()).isPresent())
            throw new ApiException(HttpStatus.CONFLICT,"Learning progress already exists");
        EmployeeLearningProgress progress=new EmployeeLearningProgress();
        progress.setEmployee(employee); progress.setResource(resource); progress.setStatus(EmployeeLearningProgress.Status.NOT_STARTED);
        progress.setUpdatedAt(LocalDateTime.now());
        return toProgress(progressRepository.save(progress));
    }
    @Transactional
    public ProgressResponse updateProgress(Long employeeId,Long resourceId,ProgressUpdate request){
        EmployeeLearningProgress progress=progressRepository.findByEmployeeIdAndResourceId(employeeId,resourceId)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Learning progress not found"));
        EmployeeLearningProgress.Status status;
        try{status=EmployeeLearningProgress.Status.valueOf(request.status().toUpperCase());}
        catch(IllegalArgumentException ex){throw new ApiException(HttpStatus.BAD_REQUEST,"Invalid learning progress status");}
        progress.setStatus(status); progress.setUpdatedAt(LocalDateTime.now());
        if(status==EmployeeLearningProgress.Status.IN_PROGRESS && progress.getStartedAt()==null) progress.setStartedAt(LocalDateTime.now());
        if(status==EmployeeLearningProgress.Status.COMPLETED) progress.setCompletedAt(LocalDateTime.now());
        if(status==EmployeeLearningProgress.Status.CANCELED) progress.setCompletedAt(null);
        return toProgress(progressRepository.save(progress));
    }
    private ResourceResponse toResource(LearningResource r){
        return new ResourceResponse(r.getId(),r.getTitle(),r.getProvider(),r.getUrl(),r.getDescription(),r.isActive(),
            r.getSkills().stream().map(Skill::getId).toList());
    }
    private ProgressResponse toProgress(EmployeeLearningProgress p){
        return new ProgressResponse(p.getEmployee().getId(),p.getResource().getId(),p.getStatus().name(),
            p.getStartedAt(),p.getCompletedAt(),p.getUpdatedAt());
    }
}
