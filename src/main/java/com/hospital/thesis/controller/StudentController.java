package com.hospital.thesis.controller;

import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;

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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;
import com.hospital.thesis.Repository.DefenseRegistrationRepository;
import com.hospital.thesis.Repository.DefenseScheduleRepository;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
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
        
        // Hiển thị danh sách đề tài nghiên cứu của sinh viên
        List<ResearchProposal> myProposals = proposalRepository.findByStudent_StudentID(student.getStudentID());

        model.addAttribute("user", user);
        model.addAttribute("student", student);
        model.addAttribute("lecturers", lecturers);
        model.addAttribute("myProposals", myProposals);

        return "student/StudentPage";
    }
    
    @GetMapping("/detail/{id}")
    public String viewProposalDetail(@PathVariable Integer id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        // Kiểm tra quyền
        if (user == null || user.getUserRole() != User.Role.student) {
            return "redirect:/login";
        }

        ResearchProposal proposal = proposalRepository.findById(id).orElse(null);
    
        // Kiểm tra quyền sở hữu đề tài
        if (proposal == null || !proposal.getStudent().getUser().getUserID().equals(user.getUserID())) {
            return "redirect:/student/page";
        }

        model.addAttribute("proposal", proposal);
        // Sử dụng chung file fragment với giảng viên (hoặc tạo file riêng nếu cần)
        return "lecturer/proposal-detail :: detailContent"; 
    }

    @GetMapping("/available-schedules")
    public String availableSchedules(
        @RequestParam(required = false) Integer day,
        @RequestParam(required = false) Integer month,
        @RequestParam(required = false) Integer year,
        @RequestParam(required = false) String room,
        Model model, HttpSession session) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.student) {
            return "redirect:/login";
        }

        Student student = studentRepository.findByUser_UserID(user.getUserID()).orElseThrow();
        
        // Lấy tất cả đề tài của sinh viên
        List<ResearchProposal> myProposals = proposalRepository.findByStudent_StudentID(student.getStudentID());
        // Thêm vào phương thức availableSchedules trong StudentController.java
        List<DefenseRegistration> myRegistrations = registrationRepository.findByStudent_StudentID(student.getStudentID());

        // List toàn bộ đề tài được duyệt (Approved) để gán cho view đăng ký lịch
        List<ResearchProposal> approvedProposals = myProposals.stream()
                .filter(p -> p.getProposalStatus() == ResearchProposal.ProposalStatus.Approved)
                .collect(Collectors.toList());
        
        List<DefenseSchedule> schedules;
        if (day != null || month != null || year != null || (room != null && !room.isEmpty())) {
            schedules = defenseScheduleRepository.findByFilters(day, month, year, room);
        } else {
            schedules = defenseScheduleRepository.findAll();
        }

        model.addAttribute("schedules", schedules);
        model.addAttribute("student", student);
        model.addAttribute("approvedProposals", approvedProposals); // Đã đồng bộ với th:if ngoài view
        model.addAttribute("myRegistrations", myRegistrations);
        
        return "student/available-schedules";
    }

    @PostMapping("/register-schedule")
    public String registerSchedule(
            @RequestParam Integer scheduleId,
            @RequestParam Integer proposalId,
            HttpSession session) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.student) {
            return "redirect:/login";
        }

        Student student = studentRepository.findByUser_UserID(user.getUserID()).orElseThrow();
        DefenseSchedule schedule = defenseScheduleRepository.findById(scheduleId).orElseThrow();
        ResearchProposal proposal = proposalRepository.findById(proposalId).orElseThrow();

        // MỚI: Kiểm tra số lượng trước khi cho đăng ký
        if (schedule.getCurrentStudents() >= schedule.getMaxStudents()) {
            return "redirect:/student/available-schedules?full";
        }

        // Kiểm tra: Học viên đã đăng ký LỊCH NÀY chưa (để tránh click đúp)
        if (registrationRepository.existsByStudent_StudentIDAndSchedule_ScheduleId(student.getStudentID(), scheduleId)) {
            return "redirect:/student/available-schedules?duplicate";
        }
        
        // MỚI: Kiểm tra: ĐỀ TÀI NÀY đã có lịch bảo vệ nào khác chưa
        if (registrationRepository.existsByProposal_ProposalID(proposalId)) {
            return "redirect:/student/available-schedules?alreadyRegistered";
            // Thêm thông báo lỗi này vào file HTML
        }

        DefenseRegistration registration = new DefenseRegistration();
        registration.setStudent(student);
        registration.setSchedule(schedule);
        registration.setProposal(proposal);
        registration.setRegisterTime(LocalDateTime.now());
        registration.setStatus("SUCCESS");

        registrationRepository.save(registration);

        // Tăng số lượng sinh viên hiện tại lên 1
        schedule.setCurrentStudents(schedule.getCurrentStudents() + 1);

        if (schedule.getCurrentStudents() >= schedule.getMaxStudents()) {
            schedule.setStatus("FULL");
        }

        defenseScheduleRepository.save(schedule);

        return "redirect:/student/available-schedules?success";
    }
}