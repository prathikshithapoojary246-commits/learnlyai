package com.learningcoach.repository;
import com.learningcoach.model.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface StudySessionRepository extends JpaRepository<StudySession,Long> {
 List<StudySession> findTop8ByOrderByStudiedAtDesc();
 long countBySubjectNameIgnoreCase(String name);
}
