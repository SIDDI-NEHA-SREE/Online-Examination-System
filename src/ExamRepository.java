package com.example.exam.repo;
import com.example.exam.model.Exam; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface ExamRepository extends JpaRepository<Exam,Long>{ Optional<Exam> findByShareToken(String token); }
