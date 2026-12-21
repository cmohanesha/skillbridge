package com.skillbridge.tracker.service;

import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class DashboardService {
    public record DashboardRow(Long employeeId,String employeeName,Long roleId,String roleName,
                               Integer readinessPercentage,Integer gapCount,Integer learningCompletedCount,
                               Integer learningInProgressCount){}
    private final EmployeeRepository employees;
    private final EmployeeSkillRepository employeeSkills;
    private final EmployeeLearningProgressRepository progress;
    private final SkillGapService gapService;
    public DashboardService(EmployeeRepository employees,EmployeeSkillRepository employeeSkills,
                            EmployeeLearningProgressRepository progress,SkillGapService gapService){
        this.employees=employees; this.employeeSkills=employeeSkills; this.progress=progress; this.gapService=gapService;
    }
    @Transactional(readOnly=true)
    public List<DashboardRow> rows(Long roleId,Integer minimumPercentage,Integer maximumPercentage,Long skillId){
        int minimum = minimumPercentage == null ? 0 : minimumPercentage;
        int maximum = maximumPercentage == null ? 100 : maximumPercentage;
        if(minimum<0 || minimum>100 || maximum<0 || maximum>100)
            throw new com.skillbridge.tracker.exception.ApiException(org.springframework.http.HttpStatus.BAD_REQUEST,"Percentage range must be from 0 to 100");
        if(minimum>maximum)
            throw new com.skillbridge.tracker.exception.ApiException(org.springframework.http.HttpStatus.BAD_REQUEST,"Minimum percentage cannot exceed maximum percentage");
        List<DashboardRow> rows=new ArrayList<>();
        for(Employee employee:employees.findAll()){
            if(employee.getDeletedAt()!=null) continue;
            for(TargetRole role:employee.getTargetRoles()){
                if(roleId!=null&&!role.getId().equals(roleId)) continue;
                var roleGap=gapService.analyze(employee.getId(),role.getId()).get(0);
                if(roleGap.incomplete()) continue;
                if(roleGap.readinessPercentage()<minimum || roleGap.readinessPercentage()>maximum) continue;
                if(skillId!=null){
                    boolean hasSkill=role.getRequiredSkills().stream().anyMatch(r->r.getSkill().getId().equals(skillId));
                    if(!hasSkill) continue;
                }
                int gapCount=(int)roleGap.gaps().stream().filter(g->g.gap()>0).count();
                int completed=(int)progress.findByEmployeeId(employee.getId()).stream()
                    .filter(p->p.getStatus()==EmployeeLearningProgress.Status.COMPLETED).count();
                int inProgress=(int)progress.findByEmployeeId(employee.getId()).stream()
                    .filter(p->p.getStatus()==EmployeeLearningProgress.Status.IN_PROGRESS).count();
                rows.add(new DashboardRow(employee.getId(),employee.getName(),role.getId(),role.getName(),
                    roleGap.readinessPercentage(),gapCount,completed,inProgress));
            }
        }
        return rows;
    }
}
