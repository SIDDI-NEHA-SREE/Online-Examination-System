package com.example.exam.service;

import com.example.exam.model.*;
import com.example.exam.repo.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ExamService {
    private final ExamRepository exams; private final StudentRepository students; private final AttemptRepository attempts;
    private final ObjectMapper mapper = new ObjectMapper(); private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public ExamService(ExamRepository e,StudentRepository s,AttemptRepository a){exams=e;students=s;attempts=a;}

    public Exam createExam(String title,int duration,MultipartFile file) throws Exception {
        if(duration<1 || duration>600) throw new IllegalArgumentException("Duration must be between 1 and 600 minutes.");
        if(file==null || file.isEmpty() || !Objects.requireNonNull(file.getOriginalFilename()).toLowerCase().endsWith(".xlsx"))
            throw new IllegalArgumentException("Please upload a valid .xlsx workbook.");
        Exam exam=new Exam(title.trim(),duration,UUID.randomUUID().toString());
        try(InputStream in=file.getInputStream(); Workbook wb=WorkbookFactory.create(in)){
            Sheet sheet=wb.getSheet("Questions"); if(sheet==null) sheet=wb.getSheetAt(0);
            DataFormatter fmt=new DataFormatter();
            Row header=sheet.getRow(0); if(header==null) throw new IllegalArgumentException("Excel sheet is empty.");
            Map<String,Integer> cols=new HashMap<>();
            for(Cell c:header) cols.put(fmt.formatCellValue(c).trim().toLowerCase(),c.getColumnIndex());
            for(String required:List.of("question","optiona","optionb","optionc","optiond","correctanswer"))
                if(!cols.containsKey(required)) throw new IllegalArgumentException("Missing Excel column: "+required);
            for(int r=1;r<=sheet.getLastRowNum();r++){
                Row row=sheet.getRow(r); if(row==null) continue;
                String q=cell(row,cols.get("question"),fmt),a=cell(row,cols.get("optiona"),fmt),b=cell(row,cols.get("optionb"),fmt),
                    c=cell(row,cols.get("optionc"),fmt),d=cell(row,cols.get("optiond"),fmt),ans=cell(row,cols.get("correctanswer"),fmt).toUpperCase();
                if(q.isBlank()) continue;
                if(a.isBlank()||b.isBlank()||c.isBlank()||d.isBlank()||!Set.of("A","B","C","D").contains(ans))
                    throw new IllegalArgumentException("Invalid options or correctAnswer in Excel row "+(r+1)+".");
                exam.addQuestion(new Question(q,a,b,c,d,ans));
            }
        }
        if(exam.getQuestions().isEmpty()) throw new IllegalArgumentException("No valid questions found in workbook.");
        return exams.save(exam);
    }
    private String cell(Row row,int index,DataFormatter fmt){Cell c=row.getCell(index);return c==null?"":fmt.formatCellValue(c).trim();}
    public Student addStudent(Exam exam,String roll,String password){
        if(roll.isBlank()||password.length()<6) throw new IllegalArgumentException("Roll number is required and password must be at least 6 characters.");
        if(students.findByExamIdAndRollNumber(exam.getId(),roll.trim()).isPresent()) throw new IllegalArgumentException("That roll number already exists for this exam.");
        return students.save(new Student(exam,roll.trim(),encoder.encode(password)));
    }
    public Student authenticate(Exam exam,String roll,String password){
        Student s=students.findByExamIdAndRollNumber(exam.getId(),roll.trim()).orElse(null);
        return s!=null && encoder.matches(password,s.getPasswordHash())?s:null;
    }
    public Attempt getOrStart(Exam exam,Student student){
        return attempts.findByExamIdAndStudentId(exam.getId(),student.getId()).orElseGet(()->attempts.save(new Attempt(exam,student)));
    }
    public Map<String,String> answers(Attempt a) throws Exception {return mapper.readValue(a.getAnswersJson(),new TypeReference<>(){});}
    public Attempt saveAnswers(Attempt a,Map<String,String> answers) throws Exception {
        if(a.isSubmitted()) return a;
        Map<String,String> safe=new HashMap<>();
        for(Question q:a.getExam().getQuestions()){
            String v=answers.get(String.valueOf(q.getId()));
            if(v!=null && Set.of("A","B","C","D").contains(v)) safe.put(String.valueOf(q.getId()),v);
        }
        a.setAnswersJson(mapper.writeValueAsString(safe)); return attempts.save(a);
    }
    public Attempt submit(Attempt a) throws Exception {
        if(a.isSubmitted()) return a;
        Map<String,String> answers=answers(a); int score=0;
        for(Question q:a.getExam().getQuestions()) if(q.getCorrectAnswer().equals(answers.get(String.valueOf(q.getId())))) score++;
        a.finish(score); return attempts.save(a);
    }
    public boolean expired(Attempt a){return LocalDateTime.now().isAfter(a.getStartedAt().plusMinutes(a.getExam().getDurationMinutes()));}
    public long secondsLeft(Attempt a){return Math.max(0,java.time.Duration.between(LocalDateTime.now(),a.getStartedAt().plusMinutes(a.getExam().getDurationMinutes())).getSeconds());}
    public List<Attempt> results(Exam e){return attempts.findByExamId(e.getId());}
}
