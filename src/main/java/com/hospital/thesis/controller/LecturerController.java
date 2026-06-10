// package com.hospital.thesis.controller;

// import com.hospital.thesis.entity.User;
// import jakarta.servlet.http.HttpSession;
// import org.springframework.stereotype.Controller;
// import org.springframework.ui.Model;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;

// @Controller
// @RequestMapping("/lecturer")
// public class LecturerController {

//     @GetMapping("/page")
//     public String lecturerPage(HttpSession session, Model model) {

//         User user = (User) session.getAttribute("currentUser");

//         // chưa đăng nhập
//         if (user == null) {
//             return "redirect:/login";
//         }

//         // không phải lecturer
//         if (user.getUserRole() == null || user.getUserRole() != User.Role.lecturer) {
//             model.addAttribute("error", "Bạn không có quyền truy cập trang này!");
//             return "redirect:/login";
//         }

//         model.addAttribute("user", user);

//         return "lecturer/lecturePage";
//     }
// }






package com.hospital.thesis.controller;

import com.hospital.thesis.entity.*;
import com.hospital.thesis.Repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/lecturer")
public class LecturerController {

    @Autowired
    private ResearchProposalRepository proposalRepository;
    
    @Autowired
    private LecturerRepository lecturerRepository;

    @GetMapping("/page")
    public String lecturerPage(HttpSession session, Model model) {

        User user = (User) session.getAttribute("currentUser");

        // chưa đăng nhập
        if (user == null) {
            return "redirect:/login";
        }

        // không phải lecturer
        if (user.getUserRole() == null || user.getUserRole() != User.Role.lecturer) {
            model.addAttribute("error", "Bạn không có quyền truy cập trang này!");
            return "redirect:/login";
        }

        // Tìm giảng viên từ UserID
        Lecturer lecturer = lecturerRepository.findByUser_UserID(user.getUserID()).orElse(null);
        
        if (lecturer == null) {
            model.addAttribute("error", "Không tìm thấy thông tin giảng viên!");
            return "lecturer/lecturePage";
        }

        // Lấy các đề nghị có giảng viên hướng dẫn là tôi
        List<ResearchProposal> proposals = proposalRepository.findByLecturer_LecturerID(lecturer.getLecturerID());

        model.addAttribute("user", user);
        model.addAttribute("lecturer", lecturer);
        model.addAttribute("proposals", proposals);

        return "lecturer/lecturePage";
    }

    @PostMapping("/approve/{id}")
    public String approveProposal(@PathVariable Integer id, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        
        if (user == null || user.getUserRole() != User.Role.lecturer) {
            return "redirect:/login";
        }

        Optional<ResearchProposal> proposalOpt = proposalRepository.findById(id);
        if (proposalOpt.isPresent()) {
            ResearchProposal proposal = proposalOpt.get();
            proposal.setProposalStatus(ResearchProposal.ProposalStatus.Approved);
            proposalRepository.save(proposal);
        }

        return "redirect:/lecturer/page";
    }

    @PostMapping("/reject/{id}")
    public String rejectProposal(@PathVariable Integer id, 
                                  @RequestParam(required = false) String reason,
                                  HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        
        if (user == null || user.getUserRole() != User.Role.lecturer) {
            return "redirect:/login";
        }

        Optional<ResearchProposal> proposalOpt = proposalRepository.findById(id);
        if (proposalOpt.isPresent()) {
            ResearchProposal proposal = proposalOpt.get();
            proposal.setProposalStatus(ResearchProposal.ProposalStatus.Rejected);
            proposal.setReviewNote(reason);
            proposalRepository.save(proposal);
        }

        return "redirect:/lecturer/page";
    }
}