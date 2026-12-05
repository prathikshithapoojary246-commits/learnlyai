package com.learningcoach.model;
import jakarta.persistence.*;
@Entity
@Table(name="subjects")
public class Subject {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 private String level;
 private Integer progress;
 private Integer targetHours;
 public Subject() {}
 public Subject(String name,String level,Integer progress,Integer targetHours){this.name=name;this.level=level;this.progress=progress;this.targetHours=targetHours;}
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getName(){return name;} public void setName(String name){this.name=name;}
 public String getLevel(){return level;} public void setLevel(String level){this.level=level;}
 public Integer getProgress(){return progress;} public void setProgress(Integer progress){this.progress=progress;}
 public Integer getTargetHours(){return targetHours;} public void setTargetHours(Integer targetHours){this.targetHours=targetHours;}
}
