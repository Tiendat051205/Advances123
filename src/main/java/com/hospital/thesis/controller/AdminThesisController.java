package com.hospital.thesis.controller;

import com.hospital.thesis.Repository.AdminDepartmentRepository;
import com.hospital.thesis.Repository.ThesisDocumentRepository;
import com.hospital.thesis.entity.AdminDepartment;
import com.hospital.thesis.entity.ThesisDocument;
import com.hospital.thesis.entity.User;
import com.hospital.thesis.service.ReceiptService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminThesisController {

    @Autowired
    private ThesisDocumentRepository thesisDocumentRepository;

    @Autowired
    private AdminDepartmentRepository adminDepartmentRepository;

    @Autowired
    private ReceiptService receiptService;

    private boolean isAdmin(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        return user != null && user.getUserRole() == User.Role.admin;
    }

    /**
     * 1. Hiển thị danh sách luận văn toàn trường cho Admin
     */
    @GetMapping("/theses")
    public String listTheses(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        List<ThesisDocument> documents = thesisDocumentRepository.findAll();
        model.addAttribute("documents", documents);

        return "admin/thesis-management";
    }

    /**
     * 2. Xem trực tuyến hoặc tải file PDF dựa trên đường dẫn tuyệt đối giống
     * Lecturer
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadOrViewThesis(@PathVariable("id") Integer documentId, HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(403).build();
        }

        try {
            ThesisDocument doc = thesisDocumentRepository.findById(documentId).orElse(null);
            if (doc == null || doc.getFilePath() == null) {
                return ResponseEntity.notFound().build();
            }

            Path filePath = Paths.get(doc.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + doc.getOriginalName() + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(resource.contentLength()))
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 3. Xử lý gửi biên nhận hồ sơ (Gọi qua Service tầng nghiệp vụ)
     */
    @PostMapping("/theses/send-receipt")
    public String sendReceipt(@RequestParam("documentId") Integer documentId,
            @RequestParam("receiverName") String receiverName,
            @RequestParam("receiverRole") String receiverRole,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        User currentUser = (User) session.getAttribute("currentUser");

        try {
            // 1. Kiểm tra luận văn trước khi xử lý biên nhận
            ThesisDocument doc = thesisDocumentRepository.findById(documentId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin luận văn này."));

            // CHẶN BẢN NHÁP: Nếu luận văn không phải bản chính thức (isFinal == false hoặc !isFinal)
            if (doc.getIsFinal() == null || !doc.getIsFinal()) {
                throw new RuntimeException("Không thể gửi giấy biên nhận cho luận văn thuộc loại Bản nháp!");
            }

            // 2. Lấy thông tin phòng ban của admin đang đăng nhập
            AdminDepartment adminDept = adminDepartmentRepository.findByUser_UserID(currentUser.getUserID())
                    .orElseThrow(() -> new RuntimeException("Tài khoản admin chưa được liên kết với phòng ban nào."));

            // 3. Gọi service thực thi toàn bộ logic nghiệp vụ liên tầng nếu hợp lệ
            receiptService.createAndSendReceipt(documentId, receiverName, receiverRole, adminDept);

            redirectAttributes.addFlashAttribute("success", "Gửi biên nhận hồ sơ thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/theses";
    }
}