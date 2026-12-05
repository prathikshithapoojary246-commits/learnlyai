package com.learningcoach.service;
import com.learningcoach.dto.SubjectRequest;
import com.learningcoach.model.Subject;
import com.learningcoach.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class SubjectService {
 private final SubjectRepository repo;
 public SubjectService(SubjectRepository repo){this.repo=repo;}
 public List<Subject> all(){return repo.findAll();}
 public Subject add(SubjectRequest r){
  if(repo.findByNameIgnoreCase(r.name().trim()).isPresent()) throw new IllegalArgumentException("That subject already exists.");
  return repo.save(new Subject(r.name().trim(),r.level(),r.progress(),r.targetHours()));
 }
 public void delete(Long id){if(!repo.existsById(id)) throw new IllegalArgumentException("Subject not found."); repo.deleteById(id);}
}
