package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.TargetRoleDtos.*;
import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.*;

@Service
public class TargetRoleService {
    private final TargetRoleRepository roles;
    private final SkillRepository skills;
    private final EmployeeRepository employees;
    private final RoleRequiredSkillRepository roleRequiredSkills;
    @Autowired
    public TargetRoleService(TargetRoleRepository roles,SkillRepository skills,EmployeeRepository employees,RoleRequiredSkillRepository roleRequiredSkills){
        this.roles=roles; this.skills=skills; this.employees=employees; this.roleRequiredSkills=roleRequiredSkills;
    }
    public TargetRoleService(TargetRoleRepository roles,SkillRepository skills,EmployeeRepository employees){
        this(roles,skills,employees,null);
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
    @Transactional(readOnly=true)
    public List<RequiredSkillResponse> listRequiredSkills(Long roleId){
        TargetRole role=roles.findById(roleId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Target role not found"));
        return role.getRequiredSkills().stream()
            .map(r->new RequiredSkillResponse(r.getSkill().getId(),r.getSkill().getName(),r.getRequiredLevel()))
            .sorted(Comparator.comparing(RequiredSkillResponse::skillName,String.CASE_INSENSITIVE_ORDER))
            .toList();
    }
    @Transactional
    public RequiredSkillResponse addRequiredSkill(Long roleId,RequiredSkill request){
        TargetRole role=roles.findById(roleId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Target role not found"));
        validateRequiredLevel(request.requiredLevel());
        Skill skill=skills.findById(request.skillId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Skill not found"));
        if(!skill.isActive()) throw new ApiException(HttpStatus.CONFLICT,"Skill is inactive");
        for(RoleRequiredSkill existing:role.getRequiredSkills()){
            if(existing.getSkill().getId().equals(request.skillId()))
                throw new ApiException(HttpStatus.CONFLICT,"Required skill already exists for this role");
        }
        RoleRequiredSkill required=new RoleRequiredSkill();
        required.setRole(role); required.setSkill(skill); required.setRequiredLevel(request.requiredLevel());
        role.getRequiredSkills().add(required);
        roles.save(role);
        if(roleRequiredSkills!=null) roleRequiredSkills.save(required);
        return new RequiredSkillResponse(skill.getId(),skill.getName(),request.requiredLevel());
    }
    @Transactional
    public RequiredSkillResponse updateRequiredSkill(Long roleId,Long skillId,RequiredSkill request){
        TargetRole role=roles.findById(roleId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Target role not found"));
        validateRequiredLevel(request.requiredLevel());
        RoleRequiredSkill required=null;
        for(RoleRequiredSkill item:role.getRequiredSkills()){
            if(item.getSkill().getId().equals(skillId)){required=item;break;}
        }
        if(required==null){
            if(roleRequiredSkills!=null){
                required=roleRequiredSkills.findByRoleIdAndSkillId(roleId,skillId)
                    .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Required skill not found"));
            }else throw new ApiException(HttpStatus.NOT_FOUND,"Required skill not found");
        }
        required.setRequiredLevel(request.requiredLevel());
        if(roleRequiredSkills!=null) roleRequiredSkills.save(required);
        else roles.save(role);
        return new RequiredSkillResponse(skillId,required.getSkill().getName(),request.requiredLevel());
    }
    @Transactional
    public void removeRequiredSkill(Long roleId,Long skillId){
        TargetRole role=roles.findById(roleId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Target role not found"));
        RoleRequiredSkill remove=null;
        for(RoleRequiredSkill item:role.getRequiredSkills()){
            if(item.getSkill().getId().equals(skillId)){remove=item;break;}
        }
        if(remove==null){
            if(roleRequiredSkills!=null){
                remove=roleRequiredSkills.findByRoleIdAndSkillId(roleId,skillId)
                    .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Required skill not found"));
            }else throw new ApiException(HttpStatus.NOT_FOUND,"Required skill not found");
        }
        role.getRequiredSkills().remove(remove);
        if(roleRequiredSkills!=null) roleRequiredSkills.delete(remove);
        else roles.save(role);
    }
    private void validateRequiredLevel(Integer level){
        if(level==null||level<1||level>5)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Required level must be from 1 to 5");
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
