package com.skillbridge.tracker.entity;

import jakarta.persistence.*;

@Entity
@Table(name="skills", indexes=@Index(name="idx_skill_active_category", columnList="active,category"))
public class Skill {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=100)
    private String name;
    @Column(nullable=false, length=100)
    private String category;
    @Column(length=500)
    private String description;
    @Column(nullable=false)
    private boolean active=true;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
