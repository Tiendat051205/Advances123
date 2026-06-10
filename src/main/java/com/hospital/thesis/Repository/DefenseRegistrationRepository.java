package com.hospital.thesis.Repository;

import com.hospital.thesis.entity.DefenseRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DefenseRegistrationRepository
        extends JpaRepository<DefenseRegistration, Integer> {

    boolean existsByStudent_StudentIDAndSchedule_ScheduleId(
            Integer studentId,
            Integer scheduleId);
}