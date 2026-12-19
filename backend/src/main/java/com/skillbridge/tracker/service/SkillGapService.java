package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.GapDtos.*;
import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class SkillGapService {
    private final EmployeeRepository employees;
    private final EmployeeSkillRepository employeeSkills;
    private final TargetRoleRepository roles;
    public SkillGapService(EmployeeRepository employees,EmployeeSkillRepository employeeSkills,TargetRoleRepository roles){
        this.employees=employees; this.employeeSkills=employeeSkills; this.roles=roles;
    }
    @Transactional(readOnly=true)
    public List<RoleGap> analyze(Long employeeId,Long roleId){
        Employee employee=employees.findByIdAndDeletedAtIsNull(employeeId)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        List<TargetRole> selectedRoles;
        if(roleId==null){
            selectedRoles=new ArrayList<>(employee.getTargetRoles());
        }else{
            TargetRole role=roles.findById(roleId)
                .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Target role not found"));
            selectedRoles=List.of(role);
        }
        return selectedRoles.stream().map(role->analyzeRole(employee,role)).toList();
    }
    private RoleGap analyzeRole(Employee employee,TargetRole role){
        if(role.getRequiredSkills().isEmpty())
            return new RoleGap(employee.getId(),role.getId(),role.getName(),null,true,List.of());
        long achieved=0;
        long required=0;
        LocalDateTime now=LocalDateTime.now();
        List<GapItem> gaps=new ArrayList<>();
        for(RoleRequiredSkill requirement:role.getRequiredSkills()){
            int req=requirement.getRequiredLevel();
            required+=req;
            EmployeeSkill assessment=employeeSkills.findByEmployeeIdAndSkillId(employee.getId(),requirement.getSkill().getId()).orElse(null);
            int current=assessment==null?0:assessment.getProficiencyLevel();
            achieved+=Math.min(current,req);
            int gap=Math.max(0,req-current);
            String state=current==0?"MISSING":current<req?"SHORTFALL":current==req?"MET":"EXCEEDED";
            gaps.add(new GapItem(requirement.getSkill().getId(),requirement.getSkill().getName(),req,current,gap,state,now));
        }
        int percentage=(int)Math.round(achieved*100.0/required);
        return new RoleGap(employee.getId(),role.getId(),role.getName(),percentage,false,gaps);
    }
}
