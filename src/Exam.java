package com.example.exam.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
public class Exam {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    @Column(nullable=false) private int durationMinutes;
    @Column(nullable=false, unique=true) private String shareToken;
    private LocalDateTime createdAt = LocalDateTime.now();
    @OneToMany(mappedBy="exam", cascade=CascadeType.ALL, orphanRemoval=true, fetch=FetchType.EAGER)
    @OrderBy("id ASC") private List<Question> questions = new ArrayList<>();
    protected Exam() {}
    public Exam(String title, int durationMinutes, String shareToken) { this.title=title; this.durationMinutes=durationMinutes; this.shareToken=shareToken; }
    public void addQuestion(Question q) { questions.add(q); q.setExam(this); }
    public Long getId(){return id;} public String getTitle(){return title;} public int getDurationMinutes(){return durationMinutes;}
    public String getShareToken(){return shareToken;} public List<Question> getQuestions(){return questions;} public LocalDateTime getCreatedAt(){return createdAt;}
}
