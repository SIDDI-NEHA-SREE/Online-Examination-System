package com.example.exam.model;

import jakarta.persistence.*;

@Entity
public class Question {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) private Exam exam;
    @Column(length=2000, nullable=false) private String prompt;
    private String optionA, optionB, optionC, optionD;
    private String correctAnswer;
    protected Question() {}
    public Question(String prompt,String a,String b,String c,String d,String answer){this.prompt=prompt;optionA=a;optionB=b;optionC=c;optionD=d;correctAnswer=answer;}
    void setExam(Exam exam){this.exam=exam;}
    public Long getId(){return id;} public String getPrompt(){return prompt;} public String getOptionA(){return optionA;}
    public String getOptionB(){return optionB;} public String getOptionC(){return optionC;} public String getOptionD(){return optionD;}
    public String getCorrectAnswer(){return correctAnswer;}
}
