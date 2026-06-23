package com.hospital.thesis.controller;

import com.hospital.thesis.Repository.AdminDepartmentRepository;
import com.hospital.thesis.Repository.LecturerRepository;
import com.hospital.thesis.Repository.ResearchProposalRepository;
import com.hospital.thesis.Repository.StudentRepository;
import com.hospital.thesis.Repository.UserRepository;
import com.hospital.thesis.entity.AdminDepartment;
import com.hospital.thesis.entity.Lecturer;
import com.hospital.thesis.entity.ResearchProposal;
import com.hospital.thesis.entity.Student;
import com.hospital.thesis.entity.User;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final LecturerRepository lecturerRepository;
    private final AdminDepartmentRepository adminDepartmentRepository;
    private final ResearchProposalRepository researchProposalRepository;

    public AdminController(UserRepository userRepository,
            StudentRepository studentRepository,
            LecturerRepository lecturerRepository,
            AdminDepartmentRepository adminDepartmentRepository,
            ResearchProposalRepository researchProposalRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.lecturerRepository = lecturerRepository;
        this.adminDepartmentRepository = adminDepartmentRepository;
        this.researchProposalRepository = researchProposalRepository;
    }

    @GetMapping({ "/dashboard", "/users" })
    public String userManagement(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        List<AccountView> accounts = new ArrayList<>();
        for (User user : userRepository.findAll(Sort.by(Sort.Direction.DESC, "userID"))) {
            accounts.add(toAccountView(user));
        }

        model.addAttribute("accounts", accounts);
        model.addAttribute("roles", User.Role.values());
        return "admin/user-management";
    }

    @PostMapping("/users")
    @Transactional
    public String createUser(@RequestParam String userName,
            @RequestParam String userPassword,
            @RequestParam User.Role userRole,
            @RequestParam(required = false) String studentFullName,
            @RequestParam(required = false) Integer studentYear,
            @RequestParam(required = false) String faculty,
            @RequestParam(required = false) String university,
            @RequestParam(required = false) String studentPhoneNumber,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfBirth,
            @RequestParam(required = false) String studentAddress,
            @RequestParam(required = false) String lecturerFullName,
            @RequestParam(required = false) String lecturerEmail,
            @RequestParam(required = false) String academicRank,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String lecturerPhoneNumber,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String departmentName,
            @RequestParam(required = false) String adminEmail,
            @RequestParam(required = false) String adminPhoneNumber,
            @RequestParam(required = false) String adminAddress,
            @RequestParam(required = false) Integer establishedYear,
            @RequestParam(required = false) String descriptions,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        if (userRepository.findByUserName(userName).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Tên đăng nhập đã tồn tại.");
            return "redirect:/admin/users";
        }

        try {
            User user = new User();
            user.setUserName(userName);
            user.setUserPassword(userPassword);
            user.setUserRole(userRole);
            user.setCreatedAt(LocalDateTime.now());
            user.setIsActive(true);
            userRepository.saveAndFlush(user);

            if (userRole == User.Role.student) {
                Student student = new Student();
                student.setUser(user);
                student.setFullName(studentFullName);
                student.setStudentYear(studentYear);
                student.setFaculty(faculty);
                student.setUniversity(university);
                student.setPhoneNumber(studentPhoneNumber);
                student.setDateOfBirth(dateOfBirth);
                student.setAddress(studentAddress);
                studentRepository.saveAndFlush(student);
            } else if (userRole == User.Role.lecturer) {
                Lecturer lecturer = new Lecturer();
                lecturer.setUser(user);
                lecturer.setFullName(lecturerFullName);
                lecturer.setEmail(lecturerEmail);
                lecturer.setAcademicRank(academicRank);
                lecturer.setDepartment(department);
                lecturer.setPhoneNumber(lecturerPhoneNumber);
                lecturer.setSpecialization(specialization);
                lecturerRepository.saveAndFlush(lecturer);
            } else {
                AdminDepartment adminDepartment = new AdminDepartment();
                adminDepartment.setUser(user);
                adminDepartment.setDepartmentName(departmentName);
                adminDepartment.setEmail(adminEmail);
                adminDepartment.setPhoneNumber(adminPhoneNumber);
                adminDepartment.setAddress(adminAddress);
                adminDepartment.setEstablishedYear(establishedYear);
                adminDepartment.setDescriptions(descriptions);
                adminDepartmentRepository.saveAndFlush(adminDepartment);
            }

            redirectAttributes.addFlashAttribute("success", "Tạo tài khoản thành công.");
        } catch (DataIntegrityViolationException ex) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            redirectAttributes.addFlashAttribute("error",
                    "Không thể tạo tài khoản. Vui lòng kiểm tra các trường bắt buộc hoặc email bị trùng.");
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete")
    @Transactional
    public String deleteUser(@RequestParam Integer userID,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getUserRole() != User.Role.admin) {
            return "redirect:/login";
        }

        if (currentUser.getUserID().equals(userID)) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa chính tài khoản đang đăng nhập.");
            return "redirect:/admin/users";
        }

        try {
            studentRepository.findByUser_UserID(userID).ifPresent(studentRepository::delete);
            lecturerRepository.findByUser_UserID(userID).ifPresent(lecturerRepository::delete);
            adminDepartmentRepository.findByUser_UserID(userID).ifPresent(adminDepartmentRepository::delete);
            userRepository.deleteById(userID);
            userRepository.flush();
            redirectAttributes.addFlashAttribute("success", "Xóa tài khoản thành công.");
        } catch (DataIntegrityViolationException ex) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            redirectAttributes.addFlashAttribute("error", "Không thể xóa tài khoản vì đang có dữ liệu liên quan.");
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/proposals")
    public String listProposals(
            @RequestParam(value = "studentName", required = false) String studentName,
            @RequestParam(value = "lecturerName", required = false) String lecturerName,
            @RequestParam(value = "proposalStatus", required = false) String proposalStatusStr,
            @RequestParam(value = "originalStatus", required = false) String originalStatusStr,
            HttpSession session, // Bổ sung tham số session ở đây để kiểm tra quyền
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        // Chuyển đổi String sang Enum an toàn, nếu chuỗi rỗng "" thì gán null để JPQL nhận diện chính xác
        ResearchProposal.ProposalStatus proposalStatus = null;
        if (proposalStatusStr != null && !proposalStatusStr.trim().isEmpty()) {
            proposalStatus = ResearchProposal.ProposalStatus.valueOf(proposalStatusStr);
        }

        ResearchProposal.OriginalDocumentStatus originalStatus = null;
        if (originalStatusStr != null && !originalStatusStr.trim().isEmpty()) {
            originalStatus = ResearchProposal.OriginalDocumentStatus.valueOf(originalStatusStr);
        }

        // Thực hiện tìm kiếm với các tham số đã chuẩn hóa
        List<ResearchProposal> proposals = researchProposalRepository.findAdminProposalsByFilters(
                studentName,
                lecturerName,
                proposalStatus,
                originalStatus,
                Sort.by(Sort.Direction.DESC, "proposalID")
        );

        model.addAttribute("proposals", proposals);

        // Giữ lại giá trị hiển thị trên Form giao diện (gửi lại đúng chuỗi ban đầu để khớp thẻ select)
        model.addAttribute("paramStudentName", studentName);
        model.addAttribute("paramLecturerName", lecturerName);
        model.addAttribute("paramProposalStatus", proposalStatusStr);
        model.addAttribute("paramOriginalStatus", originalStatusStr);

        return "admin/proposal-management";
    }

    @PostMapping("/proposals/original-status")
    @Transactional
    public String updateOriginalStatus(@RequestParam Integer proposalID,
            @RequestParam ResearchProposal.OriginalDocumentStatus originalDocumentStatus,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        ResearchProposal proposal = researchProposalRepository.findById(proposalID).orElse(null);
        if (proposal == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giấy đề nghị cần cập nhật.");
            return "redirect:/admin/proposals";
        }

        proposal.setOriginalDocumentStatus(originalDocumentStatus);
        researchProposalRepository.save(proposal);
        redirectAttributes.addFlashAttribute("success", "Cập nhật trạng thái bản gốc thành công.");
        return "redirect:/admin/proposals";
    }

    private boolean isAdmin(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        return user != null && user.getUserRole() == User.Role.admin;
    }

    private AccountView toAccountView(User user) {
        String displayName = "";
        String contact = "";

        if (user.getUserRole() == User.Role.student) {
            Student student = studentRepository.findByUser_UserID(user.getUserID()).orElse(null);
            if (student != null) {
                displayName = student.getFullName();
                contact = student.getPhoneNumber();
            }
        } else if (user.getUserRole() == User.Role.lecturer) {
            Lecturer lecturer = lecturerRepository.findByUser_UserID(user.getUserID()).orElse(null);
            if (lecturer != null) {
                displayName = lecturer.getFullName();
                contact = lecturer.getEmail();
            }
        } else if (user.getUserRole() == User.Role.admin) {
            AdminDepartment adminDepartment = adminDepartmentRepository.findByUser_UserID(user.getUserID())
                    .orElse(null);
            if (adminDepartment != null) {
                displayName = adminDepartment.getDepartmentName();
                contact = adminDepartment.getEmail();
            }
        }

        return new AccountView(user.getUserID(), user.getUserName(), user.getUserRole(),
                displayName, contact, user.getCreatedAt(), Boolean.TRUE.equals(user.getIsActive()));
    }

    public static class AccountView {
        private final Integer userID;
        private final String userName;
        private final User.Role userRole;
        private final String displayName;
        private final String contact;
        private final LocalDateTime createdAt;
        private final boolean active;

        public AccountView(Integer userID, String userName, User.Role userRole, String displayName,
                String contact, LocalDateTime createdAt, boolean active) {
            this.userID = userID;
            this.userName = userName;
            this.userRole = userRole;
            this.displayName = displayName;
            this.contact = contact;
            this.createdAt = createdAt;
            this.active = active;
        }

        public Integer getUserID() {
            return userID;
        }

        public String getUserName() {
            return userName;
        }

        public User.Role getUserRole() {
            return userRole;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getContact() {
            return contact;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public boolean isActive() {
            return active;
        }
    }
}
