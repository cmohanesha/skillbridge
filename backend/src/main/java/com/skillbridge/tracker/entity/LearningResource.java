package com.skillbridge.tracker.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="learning_resources", indexes=@Index(name="idx_resource_active", columnList="active"))
public class LearningResource {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true, length=100)
    private String courseId;
    @Column(nullable=false, length=150)
    private String title;
    @Column(nullable=false, length=100)
    private String provider;
    @Column(length=2048)
    private String url;
    @Column(length=1000)
    private String description;
    private Double durationHours;
    @Column(nullable=false)
    private boolean active=true;
    @ManyToMany
    @JoinTable(name="learning_resource_skills",
      joinColumns=@JoinColumn(name="learning_resource_id"),
      inverseJoinColumns=@JoinColumn(name="skill_id"),
      uniqueConstraints=@UniqueConstraint(columnNames={"learning_resource_id","skill_id"}))
    private Set<Skill> skills=new HashSet<>();
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getCourseId(){return courseId;} public void setCourseId(String v){courseId=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getProvider(){return provider;} public void setProvider(String v){provider=v;}
    public String getUrl(){return url;} public void setUrl(String v){url=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public Double getDurationHours(){return durationHours;} public void setDurationHours(Double v){durationHours=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
    public Set<Skill> getSkills(){return skills;} public void setSkills(Set<Skill> v){skills=v;}
}
