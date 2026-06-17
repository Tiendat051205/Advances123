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
        System.out.println("=== DANH SÁCH LUẬN VĂN ===");
        for (ThesisDocument doc : documents) {
            System.out.println("ID: " + doc.getDocumentId());
            System.out.println("File path: " + doc.getFilePath());
            System.out.println("Original name: " + doc.getOriginalName());
            System.out.println("IsFinal: " + doc.getIsFinal());
            System.out.println("---");
        }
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
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + document.getOriginalName() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}