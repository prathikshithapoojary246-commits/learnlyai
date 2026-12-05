package com.learningcoach.service;
import com.learningcoach.dto.SessionRequest;
import com.learningcoach.model.StudySession;
import com.learningcoach.repository.StudySessionRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
@Service
public class StudySessionService {
 private final StudySessionRepository repo;
 public StudySessionService(StudySessionRepository repo){this.repo=repo;}
 public List<StudySession> recent(){return repo.findTop8ByOrderByStudiedAtDesc();}
 public StudySession add(SessionRequest r){
  StudySession s=new StudySession(); s.setSubjectName(r.subjectName().trim()); s.setTopic(r.topic().trim());
  s.setMinutes(r.minutes()); s.setNotes(r.notes()==null?"":r.notes().trim()); return repo.save(s);
 }
 public long totalMinutes(){return repo.findAll().stream().mapToLong(s->s.getMinutes()==null?0:s.getMinutes()).sum();}
 public long totalSessions(){return repo.count();}

 /** Data for the charts: last 7 days, time per subject, and the current study streak. */
 public Map<String,Object> analytics(){
  List<StudySession> all=repo.findAll(); LocalDate today=LocalDate.now();
  Map<LocalDate,Long> perDay=new HashMap<>(); Map<String,Long> perSubject=new HashMap<>();
  for(StudySession s:all){
   long m=s.getMinutes()==null?0:s.getMinutes();
   if(s.getStudiedAt()!=null) perDay.merge(s.getStudiedAt().toLocalDate(),m,Long::sum);
   perSubject.merge(s.getSubjectName().trim(),m,Long::sum);
  }
  List<String> days=new ArrayList<>(); List<Long> mins=new ArrayList<>(); long week=0;
  for(int i=6;i>=0;i--){
   LocalDate d=today.minusDays(i); long m=perDay.getOrDefault(d,0L);
   days.add(d.getDayOfWeek().getDisplayName(TextStyle.SHORT,Locale.ENGLISH)); mins.add(m); week+=m;
  }
  List<Map.Entry<String,Long>> sorted=new ArrayList<>(perSubject.entrySet());
  sorted.sort((a,b)->Long.compare(b.getValue(),a.getValue()));
  List<String> names=new ArrayList<>(); List<Long> totals=new ArrayList<>();
  for(Map.Entry<String,Long> e:sorted){names.add(e.getKey()); totals.add(e.getValue());}
  int streak=0; LocalDate d=perDay.containsKey(today)?today:today.minusDays(1);
  while(perDay.containsKey(d)){streak++; d=d.minusDays(1);}
  Map<String,Object> out=new LinkedHashMap<>();
  out.put("days",days); out.put("dailyMinutes",mins); out.put("weekMinutes",week);
  out.put("subjectNames",names); out.put("subjectMinutes",totals); out.put("streak",streak);
  return out;
 }
}
