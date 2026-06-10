package com.hospital.thesis.controller;
import org.springframework.beans.factory.annotation.Autowired;
import com.hospital.thesis.entity.Student;
import com.hospital.thesis.entity.Lecturer;
import com.hospital.thesis.entity.ResearchProposal; 
import com.hospital.thesis.Repository.StudentRepository;
import com.hospital.thesis.Repository.LecturerRepository;
import com.hospital.thesis.Repository.ResearchProposalRepository; 
import com.hospital.thesis.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;
import com.hospital.thesis.Repository.DefenseRegistrationRepository;
import com.hospital.thesis.Repository.DefenseScheduleRepository;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import java.time.LocalDateTime;
import com.hospital.thesis.entity.DefenseSchedule;
import com.hospital.thesis.entity.DefenseRegistration;

@Controller
@RequestMapping("/student")
public class StudentController {
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private LecturerRepository lecturerRepository;
    @Autowired
    private ResearchProposalRepository proposalRepository;
    @Autowired
    private DefenseRegistrationRepository registrationRepository;

    @Autowired
    private DefenseScheduleRepository defenseScheduleRepository;

    @GetMapping("/page")
    public String studentPage(HttpSession session, Model model) {

        User user = (User) session.getAttribute("currentUser");

        // chưa đăng nhập
        if (user == null) {
            return "redirect:/login";
        }

        // không phải student
        if (user.getUserRole() != User.Role.student) {
            return "redirect:/login";
        }
        Student student = studentRepository.findByUser_UserID(user.getUserID()).orElse(null);
        List<Lecturer> lecturers = lecturerRepository.findAll();
        //Hiển thị danh sách đề tài nghiên cứu của sinh viên
        List<ResearchProposal> myProposals = proposalRepository.findByStudent_StudentID(student.getStudentID());
        model.addAttribute("myProposals", myProposals);

        System.out.println("=== DANH SÁCH GIẢNG VIÊN ===");
        for (Lecturer l : lecturers) {
            System.out.println("FullName: " + l.getFullName());
            System.out.println("AcademicRank: " + l.getAcademicRank());
}

        model.addAttribute("user", user);
        model.addAttribute("student", student);
        model.addAttribute("lecturers", lecturers);  // ← THÊM DÒNG NÀY
        model.addAttribute("myProposals", myProposals);


        return "student/StudentPage";
    }

    @GetMapping("/available-schedules")
    public String availableSchedules(
            Model model,
            HttpSession session) {

        User user =
                (User) session.getAttribute("currentUser");

        Student student =
                studentRepository
                        .findByUser_UserID(user.getUserID())
                        .orElseThrow();

        model.addAttribute(
                "schedules",
                defenseScheduleRepository.findByStatus("OPEN"));

        model.addAttribute(
                "myProposals",
                proposalRepository.findByStudent_StudentID(
                        student.getStudentID()));

        return "student/available-schedules";
    }

    @PostMapping("/register-schedule")
    public String registerSchedule(
            @RequestParam Integer scheduleId,
            @RequestParam Integer proposalId,
            HttpSession session) {

        User user =
                (User) session.getAttribute("currentUser");

        Student student =
                studentRepository
                        .findByUser_UserID(user.getUserID())
                        .orElseThrow();

        DefenseSchedule schedule =
                defenseScheduleRepository
                        .findById(scheduleId)
                        .orElseThrow();

        ResearchProposal proposal =
                proposalRepository
                        .findById(proposalId)
                        .orElseThrow();

        // chống đăng ký trùng
        if (registrationRepository
                .existsByStudent_StudentIDAndSchedule_ScheduleId(
                        student.getStudentID(),
                        scheduleId)) {

            return "redirect:/student/available-schedules?duplicate";
        }

        DefenseRegistration registration =
                new DefenseRegistration();

        registration.setStudent(student);
        registration.setSchedule(schedule);
        registration.setProposal(proposal);

        registration.setRegisterTime(
                LocalDateTime.now());

        registration.setStatus("PENDING");

        registrationRepository.save(registration);

        schedule.setCurrentStudents(
                schedule.getCurrentStudents() + 1);

        if (schedule.getCurrentStudents()
                >= schedule.getMaxStudents()) {

            schedule.setStatus("FULL");
        }

        defenseScheduleRepository.save(schedule);

        return "redirect:/student/available-schedules?success";
    }
}