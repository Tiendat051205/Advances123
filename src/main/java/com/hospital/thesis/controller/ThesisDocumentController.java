package com.hospital.thesis.controller;

import com.hospital.thesis.entity.*;
import com.hospital.thesis.Repository.*;
import com.hospital.thesis.service.FileStorageService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/student")
public class ThesisDocumentController {

    @Autowired
    private ThesisDocumentRepository documentRepository;
    
    @Autowired
    private ResearchProposalRepository proposalRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private LecturerRepository lecturerRepository;
    
    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/upload-thesis")
    public String showUploadForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.student) {
            return "redirect:/login";
        }
        
        Student student = studentRepository.findByUser_UserID(user.getUserID()).orElse(null);
        // Chỉ lấy các đề tài đã được duyệt (Approved)
        List<ResearchProposal> proposals = proposalRepository
            .findByStudent_StudentIDAndProposalStatus(student.getStudentID(), 
                ResearchProposal.ProposalStatus.Approved);
        
        model.addAttribute("proposals", proposals);
        return "student/upload-thesis";
    }

    @PostMapping("/upload-thesis")
    public String uploadThesis(@RequestParam("proposalId") Integer proposalId,
                               @RequestParam("file") MultipartFile file,
                               @RequestParam(value = "notes", required = false) String notes,
                               @RequestParam(value = "isFinal", defaultValue = "false") Boolean isFinal,
                               HttpSession session,
                               Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.student) {
            return "redirect:/login";
        }
        
        try {
            Student student = studentRepository.findByUser_UserID(user.getUserID()).orElse(null);
            ResearchProposal proposal = proposalRepository.findById(proposalId).orElse(null);
            
            // Lấy giảng viên hướng dẫn từ đề tài
            Lecturer lecturer = proposal.getLecturer();
            
            String filePath = fileStorageService.saveFile(file, student.getStudentID(), proposalId);
            
            ThesisDocument document = new ThesisDocument();
            document.setStudent(student);
            document.setProposal(proposal);
            document.setLecturer(lecturer);
            document.setFileName(file.getOriginalFilename());
            document.setFilePath(filePath);
            document.setFileSize(file.getSize());
            document.setOriginalName(file.getOriginalFilename());
            document.setUploadedAt(LocalDateTime.now());
            document.setSubmittedAt(LocalDateTime.now());
            document.setIsFinal(isFinal);
            document.setNotes(notes);
            
            documentRepository.save(document);
            
            model.addAttribute("success", "Nộp luận văn thành công! Luận văn đã được gửi đến giảng viên: " + lecturer.getFullName());
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi upload: " + e.getMessage());
        }
        
        return "redirect:/student/upload-thesis";
    }
    
    @GetMapping("/my-thesis")
    public String viewMyThesis(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.student) {
            return "redirect:/login";
        }
        
        Student student = studentRepository.findByUser_UserID(user.getUserID()).orElse(null);
        List<ThesisDocument> documents = documentRepository.findByStudent_StudentID(student.getStudentID());
        
        model.addAttribute("documents", documents);
        return "student/my-thesis";
    }
}