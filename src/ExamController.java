package com.example.exam.controller;

import com.example.exam.model.*;
import com.example.exam.repo.ExamRepository;
import com.example.exam.service.ExamService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;

@Controller
public class ExamController {
    private final ExamRepository exams; private final ExamService service;
    @Value("${app.teacher.username}") private String teacherUser;
    @Value("${app.teacher.password}") private String teacherPass;
    @Value("${app.base-url}") private String baseUrl;
    public ExamController(ExamRepository exams,ExamService service){this.exams=exams;this.service=service;}

    @GetMapping("/") public String home(){return "redirect:/teacher/login";}
    @GetMapping("/teacher/login") public String teacherLogin(){return "teacher-login";}
    @PostMapping("/teacher/login") public String teacherLoginPost(@RequestParam String username,@RequestParam String password,HttpSession session,Model model){
        if(teacherUser.equals(username)&&teacherPass.equals(password)){session.setAttribute("teacher",true);return "redirect:/teacher";}
        model.addAttribute("error","Invalid teacher username or password.");return "teacher-login";
    }
    private boolean teacher(HttpSession s){return Boolean.TRUE.equals(s.getAttribute("teacher"));}
    @GetMapping("/teacher") public String dashboard(HttpSession s,Model m){if(!teacher(s))return "redirect:/teacher/login";m.addAttribute("exams",exams.findAll());m.addAttribute("baseUrl",baseUrl);return "dashboard";}
    @PostMapping("/teacher/logout") public String logout(HttpSession s){s.invalidate();return "redirect:/teacher/login";}
    @PostMapping("/teacher/exams") public String create(@RequestParam String title,@RequestParam int durationMinutes,@RequestParam MultipartFile file,HttpSession s,RedirectAttributes ra){
        if(!teacher(s))return "redirect:/teacher/login";
        try{Exam e=service.createExam(title,durationMinutes,file);ra.addFlashAttribute("success","Exam created. Add students below.");return "redirect:/teacher/exams/"+e.getId();}
        catch(Exception ex){ra.addFlashAttribute("error",ex.getMessage());return "redirect:/teacher";}
    }
    @GetMapping("/teacher/exams/{id}") public String exam(@PathVariable Long id,HttpSession s,Model m){
        if(!teacher(s))return "redirect:/teacher/login";Exam e=exams.findById(id).orElseThrow();m.addAttribute("exam",e);
        m.addAttribute("shareUrl",baseUrl+"/exam/"+e.getShareToken());m.addAttribute("results",service.results(e));return "exam-admin";
    }
    @PostMapping("/teacher/exams/{id}/students") public String addStudent(@PathVariable Long id,@RequestParam String rollNumber,@RequestParam String password,HttpSession s,RedirectAttributes ra){
        if(!teacher(s))return "redirect:/teacher/login";
        try{service.addStudent(exams.findById(id).orElseThrow(),rollNumber,password);ra.addFlashAttribute("success","Student account created.");}
        catch(Exception e){ra.addFlashAttribute("error",e.getMessage());}
        return "redirect:/teacher/exams/"+id;
    }

    @GetMapping("/exam/{token}") public String studentLogin(@PathVariable String token,Model m){Exam e=exams.findByShareToken(token).orElseThrow();m.addAttribute("exam",e);return "student-login";}
    @PostMapping("/exam/{token}/login") public String studentLoginPost(@PathVariable String token,@RequestParam String rollNumber,@RequestParam String password,HttpSession session,Model m){
        Exam e=exams.findByShareToken(token).orElseThrow();Student st=service.authenticate(e,rollNumber,password);
        if(st==null){m.addAttribute("exam",e);m.addAttribute("error","Invalid roll number or password.");return "student-login";}
        Attempt a=service.getOrStart(e,st);session.setAttribute("attemptId",a.getId());session.setAttribute("examToken",token);
        return "redirect:/exam/"+token+"/take";
    }
    private Attempt current(HttpSession s,String token){
        if(!token.equals(s.getAttribute("examToken"))||s.getAttribute("attemptId")==null)throw new IllegalStateException("Please sign in again.");
        return serviceAttempt((Long)s.getAttribute("attemptId"));
    }
    private Attempt serviceAttempt(Long id){return attemptRepo.findById(id).orElseThrow();}
    @org.springframework.beans.factory.annotation.Autowired private com.example.exam.repo.AttemptRepository attemptRepo;

    @GetMapping("/exam/{token}/take") public String take(@PathVariable String token,HttpSession s,Model m) throws Exception {
        Attempt a=current(s,token);if(a.isSubmitted())return "redirect:/exam/"+token+"/result";
        if(service.expired(a)){service.submit(a);return "redirect:/exam/"+token+"/result";}
        m.addAttribute("attempt",a);m.addAttribute("exam",a.getExam());m.addAttribute("answers",service.answers(a));m.addAttribute("secondsLeft",service.secondsLeft(a));return "take-exam";
    }
    @PostMapping("/exam/{token}/autosave") @ResponseBody public Map<String,Object> autosave(@PathVariable String token,@RequestBody Map<String,String> answers,HttpSession s) throws Exception {
        Attempt a=current(s,token);if(a.isSubmitted()||service.expired(a)){if(!a.isSubmitted())service.submit(a);return Map.of("status","submitted");}
        service.saveAnswers(a,answers);return Map.of("status","saved");
    }
    @PostMapping("/exam/{token}/submit") public String submit(@PathVariable String token,HttpSession s) throws Exception {
        Attempt a=current(s,token);service.submit(a);return "redirect:/exam/"+token+"/result";
    }
    @GetMapping("/exam/{token}/result") public String result(@PathVariable String token,HttpSession s,Model m){
        Attempt a=current(s,token);if(!a.isSubmitted()&&service.expired(a)){try{service.submit(a);}catch(Exception ignored){}}
        if(!a.isSubmitted())return "redirect:/exam/"+token+"/take";
        m.addAttribute("attempt",a);m.addAttribute("exam",a.getExam());return "result";
    }
}
