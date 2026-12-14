package com.example.exam.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"exam_id","student_id"}))
public class Attempt {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Exam exam;
    @ManyToOne(optional=false) private Student student;
    @Column(length=10000) private String answersJson = "{}";
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private Integer score;
    private boolean submitted=false;
    protected Attempt() {}
    public Attempt(Exam exam,Student student){this.exam=exam;this.student=student;this.startedAt=LocalDateTime.now();}
    public Long getId(){return id;} public Exam getExam(){return exam;} public Student getStudent(){return student;}
    public String getAnswersJson(){return answersJson;} public void setAnswersJson(String s){answersJson=s;}
    public LocalDateTime getStartedAt(){return startedAt;} public LocalDateTime getSubmittedAt(){return submittedAt;}
    public Integer getScore(){return score;} public boolean isSubmitted(){return submitted;}
    public void finish(int score){this.score=score;this.submitted=true;this.submittedAt=LocalDateTime.now();}
}
