package com.hospital.thesis.controller;

import com.hospital.thesis.Repository.DefenseScheduleRepository;
import com.hospital.thesis.Repository.LecturerRepository;
import com.hospital.thesis.entity.DefenseSchedule;
import com.hospital.thesis.entity.Lecturer;
import com.hospital.thesis.entity.User;

import jakarta.servlet.http.HttpSession;

import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/lecturer/schedule")
public class LecturerScheduleController {

    @Autowired
    private DefenseScheduleRepository repository;

    @Autowired
    private LecturerRepository lecturerRepository;

    @GetMapping("/create")
    public String showForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.lecturer) {
            return "redirect:/login";
        }

        Lecturer lecturer = lecturerRepository.findByUser_UserID(user.getUserID()).orElse(null);
        model.addAttribute("lecturer", lecturer);

        return "lecturer/create-schedule";
    }

    @PostMapping("/create")
    public String create(
            @RequestParam LocalDate defenseDate,
            @RequestParam LocalTime startTime,
            @RequestParam LocalTime endTime,
            @RequestParam String room,
            @RequestParam Integer maxStudents,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.lecturer) {
            return "redirect:/login";
        }

        // Lấy giảng viên thật từ Session
        Lecturer lecturer = lecturerRepository.findByUser_UserID(user.getUserID())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin giảng viên!"));

        DefenseSchedule schedule = new DefenseSchedule();
        schedule.setDefenseDate(defenseDate);
        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);
        schedule.setRoom(room);
        schedule.setMaxStudents(maxStudents);
        schedule.setCurrentStudents(0);
        schedule.setStatus("OPEN"); // Khớp cấu trúc DEFAULT 'OPEN' của DB
        schedule.setLecturer(lecturer);

        repository.save(schedule);

        // Đưa thông báo vào FlashAttribute để chỉ hiển thị một lần sau khi Redirect
        redirectAttributes.addFlashAttribute("message", "Tạo lịch bảo vệ thành công!");

        return "redirect:/lecturer/schedule/list";
    }

    @PostMapping("/edit/{id}")
    public String updateSchedule(
            @PathVariable Integer id,
            @RequestParam LocalDate defenseDate,
            @RequestParam LocalTime startTime,
            @RequestParam LocalTime endTime,
            @RequestParam String room,
            RedirectAttributes redirectAttributes,
            HttpSession session) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.lecturer)
            return "redirect:/login";

        DefenseSchedule schedule = repository.findById(id).orElseThrow();

        // Cập nhật các thông tin được phép sửa
        schedule.setDefenseDate(defenseDate);
        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);
        schedule.setRoom(room);

        // Giữ nguyên maxStudents và các dữ liệu đăng ký cũ để an toàn hệ thống
        repository.save(schedule);

        redirectAttributes.addFlashAttribute("message", "Cập nhật thông tin lịch bảo vệ thành công!");
        return "redirect:/lecturer/schedule/list";
    }

    @PostMapping("/delete/{id}")
    public String deleteSchedule(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes,
            HttpSession session) {

        // 1. Kiểm tra bảo mật Session đăng nhập
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.lecturer) {
            return "redirect:/login";
        }

        try {
            // 2. Tìm kiếm lịch cần xóa trong database
            DefenseSchedule schedule = repository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch bảo vệ cần xóa!"));

            // 3. Rào thêm một tầng logic an toàn (Nếu bằng cách nào đó nút disable bị vượt
            // qua)
            if (schedule.getCurrentStudents() != null && schedule.getCurrentStudents() > 0) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Không thể xóa! Lịch bảo vệ này đã có học viên đăng ký.");
                return "redirect:/lecturer/schedule/list";
            }

            // 4. Tiến hành xóa khỏi cơ sở dữ liệu
            repository.delete(schedule);
            redirectAttributes.addFlashAttribute("message", "Xóa lịch bảo vệ thành công!");

        } catch (Exception e) {
            // Đề phòng lỗi ràng buộc khóa ngoại (ConstraintViolationException) ngoài ý muốn
            redirectAttributes.addFlashAttribute("errorMessage", "Đã xảy ra lỗi hệ thống khi xóa lịch bảo vệ này!");
        }

        return "redirect:/lecturer/schedule/list";
    }

    @GetMapping("/list")
    public String listSchedules(
            @RequestParam(required = false) Integer day,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String room,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getUserRole() != User.Role.lecturer) {
            return "redirect:/login";
        }

        Lecturer lecturer = lecturerRepository.findByUser_UserID(user.getUserID()).orElse(null);
        
        // Tạo điều kiện sắp xếp: Ngày sớm nhất lên đầu, nếu trùng ngày thì giờ sớm nhất
        Sort sortOrder = Sort.by(Sort.Direction.ASC, "defenseDate").and(Sort.by(Sort.Direction.ASC, "startTime"));
        // Xử lý logic lọc
        List<DefenseSchedule> schedules;
        if (day != null || month != null || year != null || (room != null && !room.isEmpty())) {
            schedules = repository.findByFilters(day, month, year, room);
        } else {
            // Sửa dòng findAll() mặc định thành có sắp xếp
            schedules = repository.findAll(sortOrder);
        }
        

        model.addAttribute("schedules", schedules);
        model.addAttribute("lecturer", lecturer);

        return "lecturer/schedule-list";
    }
}