package com.hospital.thesis.Repository;

import java.util.List;
import com.hospital.thesis.entity.DefenseRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DefenseRegistrationRepository extends JpaRepository<DefenseRegistration, Integer> {
        // Tìm tất cả các đăng ký của một sinh viên dựa trên studentID
        List<DefenseRegistration> findByStudent_StudentID(Integer studentID);
        // Kiểm tra xem đã tồn tại đăng ký nào cho đề tài này chưa
        boolean existsByProposal_ProposalID(Integer proposalId);
        // Kiểm tra xem sinh viên đã đăng ký lịch nào cho đề tài này chưa
        boolean existsByStudent_StudentIDAndSchedule_ScheduleId(Integer studentId, Integer scheduleId);
}