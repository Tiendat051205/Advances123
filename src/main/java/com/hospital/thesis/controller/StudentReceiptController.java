package com.hospital.thesis.controller;

import com.hospital.thesis.Repository.ReceiptDocumentRepository;
import com.hospital.thesis.Repository.StudentRepository;
import com.hospital.thesis.entity.ReceiptDocument;
import com.hospital.thesis.entity.Student;
import com.hospital.thesis.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentReceiptController {

    @Autowired
    private ReceiptDocumentRepository receiptDocumentRepository;

    @Autowired
    private StudentRepository studentRepository;

    private Student getLoggedStudent(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.student) {
            return null;
        }
        return studentRepository.findByUser_UserID(user.getUserID()).orElse(null);
    }

    /**
     * 1. Hiển thị danh sách giấy biên nhận của chính học viên đang đăng nhập
     */
    @GetMapping("/receipts")
    public String viewMyReceipts(HttpSession session, Model model) {
        Student currentStudent = getLoggedStudent(session);
        if (currentStudent == null) {
            return "redirect:/login";
        }

        // Tìm tất cả giấy biên nhận ứng với các luận văn của học viên này
        List<ReceiptDocument> receipts = receiptDocumentRepository.findByStudentId(currentStudent.getStudentID());
        
        model.addAttribute("receipts", receipts);
        model.addAttribute("student", currentStudent);
        
        return "student/receipt-list"; // Trả về file HTML giao diện
    }

    /**
     * 2. Học viên có thể tải hoặc xem file luận văn đi kèm với biên nhận này
     */
    @GetMapping("/receipts/download-thesis/{id}")
    public ResponseEntity<Resource> downloadThesisFromReceipt(@PathVariable("id") Integer receiptId, HttpSession session) {
        if (getLoggedStudent(session) == null) {
            return ResponseEntity.status(403).build();
        }

        try {
            ReceiptDocument receipt = receiptDocumentRepository.findById(receiptId).orElse(null);
            if (receipt == null || receipt.getThesisDocument() == null) {
                return ResponseEntity.notFound().build();
            }

            Path filePath = Paths.get(receipt.getThesisDocument().getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + receipt.getThesisDocument().getOriginalName() + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(resource.contentLength()))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}