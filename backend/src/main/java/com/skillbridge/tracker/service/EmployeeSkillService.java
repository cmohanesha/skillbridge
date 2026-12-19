package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.EmployeeSkillDtos.*;
import com.skillbridge.tracker.entity.*;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeSkillService {
    private final EmployeeRepository employees;
    private final SkillRepository skills;
    private final EmployeeSkillRepository assessments;
    public EmployeeSkillService(EmployeeRepository employees,SkillRepository skills,EmployeeSkillRepository assessments){
        this.employees=employees; this.skills=skills; this.assessments=assessments;
    }
    public List<Response> list(Long employeeId){
        employees.findByIdAndDeletedAtIsNull(employeeId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        return assessments.findByEmployeeId(employeeId).stream().map(Response::from).toList();
    }
    @Transactional
    public Response assign(Long employeeId,Request request){
        Employee employee=employees.findByIdAndDeletedAtIsNull(employeeId)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        Skill skill=skills.findById(request.skillId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Skill not found"));
        if(!skill.isActive()) throw new ApiException(HttpStatus.CONFLICT,"Skill is inactive");
        if(request.proficiencyLevel()<1 || request.proficiencyLevel()>5)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Proficiency level must be from 1 to 5");
        if(assessments.findByEmployeeIdAndSkillId(employeeId,request.skillId()).isPresent())
            throw new ApiException(HttpStatus.CONFLICT,"Employee skill assignment already exists");
        LocalDate date=request.assessmentDate()==null?LocalDate.now():request.assessmentDate();
        if(date.isAfter(LocalDate.now())) throw new ApiException(HttpStatus.BAD_REQUEST,"Assessment date cannot be in the future");
        EmployeeSkill es=new EmployeeSkill();
        es.setEmployee(employee); es.setSkill(skill); es.setProficiencyLevel(request.proficiencyLevel());
        es.setAssessmentDate(date); es.setAssessedBy("ADMINISTRATOR");
        return Response.from(assessments.save(es));
    }
    @Transactional
    public Response update(Long employeeId,Long skillId,UpdateRequest request){
        EmployeeSkill es=assessments.findByEmployeeIdAndSkillId(employeeId,skillId)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee skill not found"));
        if(request.proficiencyLevel()<1 || request.proficiencyLevel()>5)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Proficiency level must be from 1 to 5");
        LocalDate date=request.assessmentDate()==null?LocalDate.now():request.assessmentDate();
        if(date.isAfter(LocalDate.now()))
            throw new ApiException(HttpStatus.BAD_REQUEST,"Assessment date cannot be in the future");
        es.setProficiencyLevel(request.proficiencyLevel());
        es.setAssessmentDate(date);
        es.setAssessedBy("ADMINISTRATOR");
        return Response.from(assessments.save(es));
    }
    @Transactional
    public void remove(Long employeeId,Long skillId){
        EmployeeSkill es=assessments.findByEmployeeIdAndSkillId(employeeId,skillId)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee skill not found"));
        assessments.delete(es);
    }
}
