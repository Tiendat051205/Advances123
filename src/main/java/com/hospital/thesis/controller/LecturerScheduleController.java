package com.hospital.thesis.controller;

import com.hospital.thesis.Repository.DefenseScheduleRepository;
import com.hospital.thesis.Repository.LecturerRepository;

import com.hospital.thesis.entity.DefenseSchedule;
import com.hospital.thesis.entity.Lecturer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/lecturer/schedule")
public class LecturerScheduleController {

    @Autowired
    private DefenseScheduleRepository repository;

    @Autowired
    private LecturerRepository lecturerRepository;

    @GetMapping("/create")
    public String showForm() {
        return "lecturer/create-schedule";
    }

    @PostMapping("/create")
    public String create(
            @RequestParam LocalDate defenseDate,
            @RequestParam LocalTime startTime,
            @RequestParam LocalTime endTime,
            @RequestParam String room,
            @RequestParam Integer maxStudents) {

        // tạm lấy giảng viên id = 1 để test
        Lecturer lecturer =
                lecturerRepository.findById(1)
                        .orElseThrow();

        DefenseSchedule schedule =
                new DefenseSchedule();

        schedule.setDefenseDate(defenseDate);
        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);
        schedule.setRoom(room);

        schedule.setMaxStudents(maxStudents);

        schedule.setCurrentStudents(0);

        schedule.setStatus("OPEN");

        schedule.setLecturer(lecturer);

        repository.save(schedule);

        return "redirect:/lecturer/schedule/list";
    }

    @GetMapping("/list")
    public String listSchedules(Model model) {

        model.addAttribute(
                "schedules",
                repository.findAll());

        model.addAttribute(
                "message",
                "✅ Tạo lịch bảo vệ thành công");

        return "lecturer/schedule-list";
    }
}