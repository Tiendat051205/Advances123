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

    @GetMapping({"/page","/lecturePage"})
    public String lecturerPage(
            @RequestParam(required = false) Integer proposalId,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String status,
            HttpSession session, 
            Model model) {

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

        // Chuyển đổi trạng thái từ chuỗi String sang Enum một cách an toàn
        ResearchProposal.ProposalStatus enumStatus = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                enumStatus = ResearchProposal.ProposalStatus.valueOf(status);
            } catch (IllegalArgumentException e) {
                // Nếu chuỗi không khớp với Enum nào, bỏ qua bộ lọc trạng thái
                enumStatus = null; 
            }
        }

        // Thực hiện tìm kiếm thông qua bộ lọc mới
        List<ResearchProposal> proposals = proposalRepository.findByFilters(
                lecturer.getLecturerID(), 
                proposalId, 
                studentName, 
                enumStatus
        );

        // Đẩy lại dữ liệu chuỗi cũ (status) lên giao diện để Thymeleaf giữ trạng thái selected
        model.addAttribute("proposalId", proposalId);
        model.addAttribute("studentName", studentName);
        model.addAttribute("status", status);

        model.addAttribute("user", user);
        model.addAttribute("lecturer", lecturer);
        model.addAttribute("proposals", proposals);

        return "lecturer/lecturePage";
    }

    //hàm trả về chi tiết form giấy đề nghị
    @GetMapping("/detail/{id}")
    public String viewProposalDetail(@PathVariable Integer id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.lecturer) {
            return "redirect:/login";
        }

        // Lấy thông tin chi tiết đề tài từ database
        ResearchProposal proposal = proposalRepository.findById(id)
            .orElse(null);

        if (proposal == null) {
            model.addAttribute("error", "Không tìm thấy đề tài!");
            return "redirect:/lecturer/page";
        }

        model.addAttribute("proposal", proposal);
        return "lecturer/proposal-detail :: detailContent"; // Sử dụng fragment "detailContent" từ proposal-detail.html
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
    public String rejectProposal(@PathVariable Integer id, @RequestParam(required = false) String reason, HttpSession session) {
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