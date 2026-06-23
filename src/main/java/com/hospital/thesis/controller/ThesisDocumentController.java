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

import java.nio.file.Paths;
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
        // 2. KHỞI TẠO BIẾN DOCUMENTS
        List<ThesisDocument> documents = documentRepository.findByStudent_StudentID(student.getStudentID());
        // Chỉ lấy các đề tài đã được duyệt (Approved)
        List<ResearchProposal> proposals = proposalRepository
                .findByStudent_StudentIDAndProposalStatus(student.getStudentID(),
                        ResearchProposal.ProposalStatus.Approved);

        // THÊM DÒNG NÀY ĐỂ TRUYỀN STUDENT VÀO VIEW
        model.addAttribute("student", student);
        model.addAttribute("proposals", proposals);
        model.addAttribute("documents", documents);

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

            // TRUYỀN THÊM TÊN HỌC VIÊN: Khớp hoàn toàn với hàm mới của FileStorageService
            String filePath = fileStorageService.saveFile(file, student.getStudentID(), student.getFullName(), proposalId);

            // TỐI ƯU: Trích xuất tên file đã được format duy nhất trong ổ đĩa hệ thống
            String standardizedFileName = Paths.get(filePath).getFileName().toString();

            ThesisDocument document = new ThesisDocument();
            document.setStudent(student);
            document.setProposal(proposal);
            document.setLecturer(lecturer);
            
            // fileName: Lưu tên chuẩn hóa (chứa timestamp, không dấu) để tìm kiếm thực tế khi cần
            document.setFileName(standardizedFileName);
            document.setFilePath(filePath);
            document.setFileSize(file.getSize());
            
            // originalName: Giữ tên gốc lúc học viên tải lên để hiển thị lên giao diện cho đẹp
            document.setOriginalName(file.getOriginalFilename());
            
            document.setUploadedAt(LocalDateTime.now());
            document.setSubmittedAt(LocalDateTime.now());
            document.setIsFinal(isFinal);
            document.setNotes(notes);

            documentRepository.save(document);

            model.addAttribute("success",
                    "Nộp luận văn thành công! Luận văn đã được gửi đến giảng viên: " + lecturer.getFullName());
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi upload: " + e.getMessage());
        }

        return "redirect:/student/upload-thesis";
    }
}