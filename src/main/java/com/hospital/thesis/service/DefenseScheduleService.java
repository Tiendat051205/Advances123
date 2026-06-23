package com.hospital.thesis.service;

import com.hospital.thesis.Repository.DefenseScheduleRepository;
import com.hospital.thesis.entity.DefenseSchedule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DefenseScheduleService {

    @Autowired
    private DefenseScheduleRepository repository;

    // Giảng viên tạo lịch
    public DefenseSchedule createSchedule(
            DefenseSchedule schedule) {

        schedule.setCurrentStudents(0);
        schedule.setStatus("OPEN");

        return repository.save(schedule);
    }

    // Lấy các lịch còn trống
    public List<DefenseSchedule> getOpenSchedules() {
        return repository.findByStatus("OPEN");
    }
}