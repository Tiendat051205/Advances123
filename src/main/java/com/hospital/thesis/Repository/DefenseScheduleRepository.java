package com.hospital.thesis.Repository;

import com.hospital.thesis.entity.DefenseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DefenseScheduleRepository
        extends JpaRepository<DefenseSchedule, Integer> {

    List<DefenseSchedule> findByStatus(String status);
}