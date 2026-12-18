package com.skillbridge.tracker.entity;

import jakarta.persistence.*;

@Entity
@Table(name="role_required_skills",
 uniqueConstraints=@UniqueConstraint(name="uk_role_skill", columnNames={"role_id","skill_id"}),
 indexes=@Index(name="idx_role_skill", columnList="role_id,skill_id"))
public class RoleRequiredSkill {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="role_id")
    private TargetRole role;
    @ManyToOne(optional=false) @JoinColumn(name="skill_id")
    private Skill skill;
    @Column(name="required_level", nullable=false)
    private Integer requiredLevel;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public TargetRole getRole(){return role;} public void setRole(TargetRole v){role=v;}
    public Skill getSkill(){return skill;} public void setSkill(Skill v){skill=v;}
    public Integer getRequiredLevel(){return requiredLevel;} public void setRequiredLevel(Integer v){requiredLevel=v;}
}
