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
    @Transactional(readOnly=true)
    public ResourceResponse getResource(Long resourceId){
        LearningResource resource=resources.findById(resourceId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Learning resource not found"));
        return toResource(resource);
    }
    @Transactional
    public ResourceResponse createResource(ResourceRequest request){
        validateResourceRequest(request);
        if(resources.findByCourseId(request.courseId()).isPresent())
            throw new ApiException(HttpStatus.CONFLICT,"Learning resource course ID already exists");
        LearningResource resource=new LearningResource();
        applyResource(resource,request);
        return toResource(resources.save(resource));
    }
    @Transactional
    public ResourceResponse updateResource(Long resourceId,ResourceRequest request){
        validateResourceRequest(request);
        LearningResource resource=resources.findById(resourceId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Learning resource not found"));
        resources.findByCourseId(request.courseId()).ifPresent(existing->{
            if(!existing.getId().equals(resourceId))
                throw new ApiException(HttpStatus.CONFLICT,"Learning resource course ID already exists");
        });
        applyResource(resource,request);
        return toResource(resources.save(resource));
    }
    @Transactional
    public void deleteResource(Long resourceId){
        LearningResource resource=resources.findById(resourceId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Learning resource not found"));
        boolean hasProgress=progressRepository.findAll().stream()
            .anyMatch(progress->progress.getResource()!=null && progress.getResource().getId().equals(resourceId));
        if(hasProgress){
            resource.setActive(false);
            resources.save(resource);
        }else{
            resources.delete(resource);
        }
    }
    private void validateResourceRequest(ResourceRequest request){
        if(request.courseId()==null || request.courseId().isBlank())
            throw new ApiException(HttpStatus.BAD_REQUEST,"Course ID is required");
        if(request.durationHours()!=null && request.durationHours()<0)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Duration hours must not be negative");
        if(request.skillIds()==null || request.skillIds().isEmpty())
            throw new ApiException(HttpStatus.BAD_REQUEST,"At least one skill is required");
    }
    private void applyResource(LearningResource resource,ResourceRequest request){
        resource.setCourseId(request.courseId().trim());
        resource.setTitle(request.title());
        resource.setProvider(request.provider()==null||request.provider().isBlank()?"Internal Academy":request.provider());
        resource.setUrl(request.url());
        resource.setDescription(request.description());
        resource.setDurationHours(request.durationHours());
        resource.setActive(request.active()!=null&&request.active());
        resource.setSkills(new HashSet<>());
        Set<Long> seen=new HashSet<>();
        for(Long skillId:request.skillIds()){
            if(!seen.add(skillId)) throw new ApiException(HttpStatus.CONFLICT,"Duplicate skill mapping");
            Skill skill=skills.findById(skillId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Skill not found"));
            resource.getSkills().add(skill);
        }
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
    @Transactional(readOnly=true)
    public ProgressSummary progressSummary(Long employeeId){
        List<ProgressResponse> progress=progressList(employeeId);
        int tracked=progress.size();
        int completed=(int)progress.stream().filter(p->"COMPLETED".equals(p.status())).count();
        int percentage=tracked==0?0:(int)Math.round(completed*100.0/tracked);
        return new ProgressSummary(progress,percentage,tracked,completed);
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
        EmployeeLearningProgress.Status current=progress.getStatus();
        if(status==current && (status==EmployeeLearningProgress.Status.IN_PROGRESS || status==EmployeeLearningProgress.Status.COMPLETED))
            return toProgress(progress);
        if(status==EmployeeLearningProgress.Status.IN_PROGRESS && current!=EmployeeLearningProgress.Status.NOT_STARTED)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Start Learning is allowed only from NOT_STARTED");
        if(status==EmployeeLearningProgress.Status.COMPLETED && current!=EmployeeLearningProgress.Status.IN_PROGRESS)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Complete Learning is allowed only from IN_PROGRESS");
        if(status==EmployeeLearningProgress.Status.CANCELED)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Canceled is not supported for the SPEC-004 learning lifecycle");
        progress.setStatus(status); progress.setUpdatedAt(LocalDateTime.now());
        if(status==EmployeeLearningProgress.Status.IN_PROGRESS && progress.getStartedAt()==null) progress.setStartedAt(LocalDateTime.now());
        if(status==EmployeeLearningProgress.Status.COMPLETED) progress.setCompletedAt(LocalDateTime.now());
        return toProgress(progressRepository.save(progress));
    }
    @Transactional
    public ProgressResponse startLearning(Long employeeId,Long resourceId){
        EmployeeLearningProgress progress=progressRepository.findByEmployeeIdAndResourceId(employeeId,resourceId).orElse(null);
        if(progress==null){
            progress=createProgressEntity(employeeId,resourceId);
        }
        if(progress.getStatus()==EmployeeLearningProgress.Status.COMPLETED)
            return toProgress(progress);
        if(progress.getStatus()==EmployeeLearningProgress.Status.IN_PROGRESS)
            return toProgress(progress);
        if(progress.getStatus()!=EmployeeLearningProgress.Status.NOT_STARTED)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Learning cannot be started from the current status");
        progress.setStatus(EmployeeLearningProgress.Status.IN_PROGRESS);
        progress.setStartedAt(LocalDateTime.now());
        progress.setUpdatedAt(LocalDateTime.now());
        return toProgress(progressRepository.save(progress));
    }
    @Transactional
    public ProgressResponse completeLearning(Long employeeId,Long resourceId){
        EmployeeLearningProgress progress=progressRepository.findByEmployeeIdAndResourceId(employeeId,resourceId)
            .orElseThrow(()->new ApiException(HttpStatus.CONFLICT,"Start Learning before completing the resource"));
        if(progress.getStatus()==EmployeeLearningProgress.Status.COMPLETED)
            return toProgress(progress);
        if(progress.getStatus()!=EmployeeLearningProgress.Status.IN_PROGRESS)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Complete Learning is allowed only from IN_PROGRESS");
        progress.setStatus(EmployeeLearningProgress.Status.COMPLETED);
        progress.setCompletedAt(LocalDateTime.now());
        progress.setUpdatedAt(LocalDateTime.now());
        return toProgress(progressRepository.save(progress));
    }
    private EmployeeLearningProgress createProgressEntity(Long employeeId,Long resourceId){
        Employee employee=employees.findByIdAndDeletedAtIsNull(employeeId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        LearningResource resource=resources.findById(resourceId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Learning resource not found"));
        EmployeeLearningProgress progress=new EmployeeLearningProgress();
        progress.setEmployee(employee);
        progress.setResource(resource);
        progress.setStatus(EmployeeLearningProgress.Status.NOT_STARTED);
        progress.setUpdatedAt(LocalDateTime.now());
        return progress;
    }
    private ResourceResponse toResource(LearningResource r){
        return new ResourceResponse(r.getId(),r.getCourseId(),r.getTitle(),r.getProvider(),r.getUrl(),r.getDescription(),r.getDurationHours(),r.isActive(),
            r.getSkills().stream().map(Skill::getId).toList());
    }
    private ProgressResponse toProgress(EmployeeLearningProgress p){
        return new ProgressResponse(p.getEmployee().getId(),p.getResource().getId(),p.getStatus().name(),
            p.getStartedAt(),p.getCompletedAt(),p.getUpdatedAt());
    }
}
