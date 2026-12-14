package com.example.exam.model;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"exam_id","rollNumber"}))
public class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Exam exam;
    @Column(nullable=false) private String rollNumber;
    @Column(nullable=false) private String passwordHash;
    protected Student() {}
    public Student(Exam exam,String rollNumber,String passwordHash){this.exam=exam;this.rollNumber=rollNumber;this.passwordHash=passwordHash;}
    public Long getId(){return id;} public Exam getExam(){return exam;} public String getRollNumber(){return rollNumber;} public String getPasswordHash(){return passwordHash;}
}
