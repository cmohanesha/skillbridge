package com.skillbridge.tracker.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="employee_skills",
 uniqueConstraints=@UniqueConstraint(name="uk_employee_skill", columnNames={"employee_id","skill_id"}),
 indexes=@Index(name="idx_employee_skill_level", columnList="skill_id,proficiency_level"))
public class EmployeeSkill {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="employee_id")
    private Employee employee;
    @ManyToOne(optional=false) @JoinColumn(name="skill_id")
    private Skill skill;
    @Column(name="proficiency_level", nullable=false)
    private Integer proficiencyLevel;
    @Column(name="assessment_date", nullable=false)
    private LocalDate assessmentDate;
    private String assessedBy;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;}
    public Skill getSkill(){return skill;} public void setSkill(Skill v){skill=v;}
    public Integer getProficiencyLevel(){return proficiencyLevel;} public void setProficiencyLevel(Integer v){proficiencyLevel=v;}
    public LocalDate getAssessmentDate(){return assessmentDate;} public void setAssessmentDate(LocalDate v){assessmentDate=v;}
    public String getAssessedBy(){return assessedBy;} public void setAssessedBy(String v){assessedBy=v;}
}
