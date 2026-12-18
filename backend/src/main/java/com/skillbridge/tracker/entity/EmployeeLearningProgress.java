package com.skillbridge.tracker.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="employee_learning_progress",
 uniqueConstraints=@UniqueConstraint(name="uk_employee_resource", columnNames={"employee_id","learning_resource_id"}),
 indexes=@Index(name="idx_progress_employee_status", columnList="employee_id,status"))
public class EmployeeLearningProgress {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="employee_id")
    private Employee employee;
    @ManyToOne(optional=false) @JoinColumn(name="learning_resource_id")
    private LearningResource resource;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private Status status=Status.NOT_STARTED;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime updatedAt=LocalDateTime.now();
    public enum Status { NOT_STARTED, IN_PROGRESS, COMPLETED, CANCELED }
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;}
    public LearningResource getResource(){return resource;} public void setResource(LearningResource v){resource=v;}
    public Status getStatus(){return status;} public void setStatus(Status v){status=v;}
    public LocalDateTime getStartedAt(){return startedAt;} public void setStartedAt(LocalDateTime v){startedAt=v;}
    public LocalDateTime getCompletedAt(){return completedAt;} public void setCompletedAt(LocalDateTime v){completedAt=v;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
}
