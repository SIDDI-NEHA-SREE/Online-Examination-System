package com.example.exam.repo;
import com.example.exam.model.Attempt; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional; import java.util.List;
public interface AttemptRepository extends JpaRepository<Attempt,Long>{ Optional<Attempt> findByExamIdAndStudentId(Long examId,Long studentId); List<Attempt> findByExamId(Long examId); }
