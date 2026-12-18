package com.skillbridge.tracker.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="target_roles", indexes=@Index(name="idx_role_status", columnList="status"))
public class TargetRole {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=100)
    private String name;
    @Column(length=500)
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private Status status=Status.DRAFT;
    @OneToMany(mappedBy="role", cascade=CascadeType.ALL, orphanRemoval=true)
    private Set<RoleRequiredSkill> requiredSkills=new HashSet<>();
    public enum Status { DRAFT, ACTIVE, INACTIVE }
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public Status getStatus(){return status;} public void setStatus(Status v){status=v;}
    public Set<RoleRequiredSkill> getRequiredSkills(){return requiredSkills;} public void setRequiredSkills(Set<RoleRequiredSkill> v){requiredSkills=v;}
}
