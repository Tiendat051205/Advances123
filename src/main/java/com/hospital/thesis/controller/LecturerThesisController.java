package com.hospital.thesis.controller;

import com.hospital.thesis.entity.*;
import com.hospital.thesis.Repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
@RequestMapping("/lecturer")
public class LecturerThesisController {

    @Autowired
    private ThesisDocumentRepository documentRepository;
    
    @Autowired
    private LecturerRepository lecturerRepository;

    @GetMapping("/thesis-list")
    public String viewStudentThesis(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.lecturer) {
            return "redirect:/login";
        }
        
        Lecturer lecturer = lecturerRepository.findByUser_UserID(user.getUserID()).orElse(null);
        // Lấy tất cả luận văn gửi cho giảng viên này
        List<ThesisDocument> documents = documentRepository.findByLecturer_LecturerID(lecturer.getLecturerID());
        // LOG ĐỂ KIỂM TRA
        for (ThesisDocument doc : documents) {
            if (doc.getStudent() == null) System.out.println("CẢNH BÁO: Luận văn ID " + doc.getDocumentId() + " bị mất liên kết với Student!");
            if (doc.getProposal() == null) System.out.println("CẢNH BÁO: Luận văn ID " + doc.getDocumentId() + " bị mất liên kết với Proposal!");
            if (doc.getLecturer() == null) System.out.println("CẢNH BÁO: Luận văn ID " + doc.getDocumentId() + " bị mất liên kết với Lecturer!");       
        }
        System.out.println("=== DANH SÁCH LUẬN VĂN ===");
        for (ThesisDocument doc : documents) {
            System.out.println("ID: " + doc.getDocumentId());
            System.out.println("File path: " + doc.getFilePath());
            System.out.println("Original name: " + doc.getOriginalName());
            System.out.println("IsFinal: " + doc.getIsFinal());
            System.out.println("---");
        }
        System.out.println("Số lượng luận văn tìm thấy: " + (documents != null ? documents.size() : "null"));
        model.addAttribute("documents", documents);
        model.addAttribute("lecturer", lecturer);
        return "lecturer/thesis-list";
    }
    
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadThesis(@PathVariable Integer id) {
        try {
            ThesisDocument document = documentRepository.findById(id).orElse(null);
            if (document == null) {
                return ResponseEntity.notFound().build();
            }
        
            Path filePath = Paths.get(document.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());
        
            if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + document.getOriginalName() + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                    // Thêm dòng này để trình duyệt biết dung lượng file
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(resource.contentLength())) 
                    .body(resource);
        } catch (Exception e) {
        return ResponseEntity.internalServerError().build();
        }
    }
}