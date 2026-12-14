package com.example.exam.repo;
import com.example.exam.model.Student; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface StudentRepository extends JpaRepository<Student,Long>{ Optional<Student> findByExamIdAndRollNumber(Long examId,String roll); }
