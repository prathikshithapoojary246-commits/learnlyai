package com.learningcoach.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name="study_sessions")
public class StudySession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String subjectName;
 @Column(nullable=false) private String topic;
 private Integer minutes;
 @Column(length=1000) private String notes;
 private LocalDateTime studiedAt;
 public StudySession() {}
 @PrePersist public void beforeSave(){if(studiedAt==null) studiedAt=LocalDateTime.now();}
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getSubjectName(){return subjectName;} public void setSubjectName(String v){subjectName=v;}
 public String getTopic(){return topic;} public void setTopic(String v){topic=v;}
 public Integer getMinutes(){return minutes;} public void setMinutes(Integer v){minutes=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
 public LocalDateTime getStudiedAt(){return studiedAt;} public void setStudiedAt(LocalDateTime v){studiedAt=v;}
}
