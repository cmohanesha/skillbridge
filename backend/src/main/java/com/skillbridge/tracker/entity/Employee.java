package com.skillbridge.tracker.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="employees", indexes=@Index(name="idx_employee_status_deleted", columnList="status,deleted_at"))
public class Employee {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=50)
    private String employeeNumber;
    @Column(nullable=false, length=120)
    private String name;
    @Column(nullable=false, length=100)
    private String department;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private Status status = Status.ACTIVE;
    @Column(name="deleted_at")
    private LocalDateTime deletedAt;
    @ManyToOne
    @JoinColumn(name="current_role_id")
    private TargetRole currentRole;
    @OneToMany(mappedBy="employee", cascade=CascadeType.ALL, orphanRemoval=true)
    private Set<EmployeeSkill> skills = new HashSet<>();
    @ManyToMany
    @JoinTable(name="employee_target_roles",
        joinColumns=@JoinColumn(name="employee_id"),
        inverseJoinColumns=@JoinColumn(name="role_id"),
        uniqueConstraints=@UniqueConstraint(columnNames={"employee_id","role_id"}))
    private Set<TargetRole> targetRoles = new HashSet<>();

    public enum Status { ACTIVE, INACTIVE }

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getEmployeeNumber(){return employeeNumber;} public void setEmployeeNumber(String v){employeeNumber=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
    public Status getStatus(){return status;} public void setStatus(Status v){status=v;}
    public LocalDateTime getDeletedAt(){return deletedAt;} public void setDeletedAt(LocalDateTime v){deletedAt=v;}
    public TargetRole getCurrentRole(){return currentRole;} public void setCurrentRole(TargetRole v){currentRole=v;}
    public Set<EmployeeSkill> getSkills(){return skills;} public void setSkills(Set<EmployeeSkill> v){skills=v;}
    public Set<TargetRole> getTargetRoles(){return targetRoles;} public void setTargetRoles(Set<TargetRole> v){targetRoles=v;}
}
