package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.TargetRoleDtos.*;
import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class TargetRoleService {
    private final TargetRoleRepository roles;
    private final SkillRepository skills;
    private final EmployeeRepository employees;
    public TargetRoleService(TargetRoleRepository roles,SkillRepository skills,EmployeeRepository employees){
        this.roles=roles; this.skills=skills; this.employees=employees;
    }
    @Transactional(readOnly=true)
    public List<Response> list(){return roles.findAll().stream().map(this::toResponse).toList();}
    @Transactional(readOnly=true)
    public Response get(Long id){return toResponse(roles.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Target role not found")));}
    @Transactional
    public Response create(Request request){
        if(request.requiredSkills()==null) throw new ApiException(HttpStatus.BAD_REQUEST,"Required skills must be provided");
        if(roles.existsByNameIgnoreCase(request.name())) throw new ApiException(HttpStatus.CONFLICT,"Target role name already exists");
        TargetRole role=new TargetRole(); role.setName(request.name()); role.setDescription(request.description()); role.setStatus(request.status());
        applyRequirements(role,request.requiredSkills());
        return toResponse(roles.save(role));
    }
    @Transactional
    public Response update(Long id,Request request){
        TargetRole role=roles.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Target role not found"));
        role.setName(request.name()); role.setDescription(request.description()); role.setStatus(request.status());
        role.getRequiredSkills().clear();
        applyRequirements(role,request.requiredSkills()==null?List.of():request.requiredSkills());
        return toResponse(roles.save(role));
    }
    @Transactional
    public void deactivate(Long id){
        TargetRole role=roles.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Target role not found"));
        role.setStatus(TargetRole.Status.INACTIVE); roles.save(role);
    }
    @Transactional
    public void assign(Long employeeId,Long roleId){
        Employee employee=employees.findByIdAndDeletedAtIsNull(employeeId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        TargetRole role=roles.findById(roleId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Target role not found"));
        if(role.getStatus()!=TargetRole.Status.ACTIVE) throw new ApiException(HttpStatus.CONFLICT,"Target role is not active");
        if(employee.getTargetRoles().contains(role)) throw new ApiException(HttpStatus.CONFLICT,"Role already assigned");
        employee.getTargetRoles().add(role); employees.save(employee);
    }
    @Transactional
    public void removeAssignment(Long employeeId,Long roleId){
        Employee employee=employees.findByIdAndDeletedAtIsNull(employeeId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        TargetRole role=roles.findById(roleId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Target role not found"));
        if(!employee.getTargetRoles().remove(role)) throw new ApiException(HttpStatus.NOT_FOUND,"Role assignment not found");
        employees.save(employee);
    }
    private void applyRequirements(TargetRole role,List<RequiredSkill> requirements){
        Set<Long> seen=new HashSet<>();
        for(RequiredSkill item:requirements){
            if(!seen.add(item.skillId())) throw new ApiException(HttpStatus.CONFLICT,"Duplicate required skill");
            Skill skill=skills.findById(item.skillId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Skill not found"));
            if(!skill.isActive()) throw new ApiException(HttpStatus.CONFLICT,"Skill is inactive");
            if(item.requiredLevel()<1||item.requiredLevel()>5) throw new ApiException(HttpStatus.BAD_REQUEST,"Required level must be from 1 to 5");
            RoleRequiredSkill r=new RoleRequiredSkill(); r.setRole(role); r.setSkill(skill); r.setRequiredLevel(item.requiredLevel());
            role.getRequiredSkills().add(r);
        }
    }
    private Response toResponse(TargetRole role){
        List<RequiredSkillResponse> req=role.getRequiredSkills().stream()
            .map(r->new RequiredSkillResponse(r.getSkill().getId(),r.getSkill().getName(),r.getRequiredLevel())).toList();
        return new Response(role.getId(),role.getName(),role.getDescription(),role.getStatus(),req);
    }
}
