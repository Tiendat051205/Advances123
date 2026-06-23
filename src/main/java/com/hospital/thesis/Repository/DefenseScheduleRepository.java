package com.hospital.thesis.Repository;

import com.hospital.thesis.entity.DefenseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface DefenseScheduleRepository extends JpaRepository<DefenseSchedule, Integer> {
    
    // Giữ nguyên phương thức cũ
    List<DefenseSchedule> findByStatus(String status);
    
    // Thêm phương thức tìm kiếm với bộ lọc ngày và phòng
    // Dùng LIKE để tìm kiếm tương đối (ví dụ: nhập "101" sẽ ra "101-A1")
    @Query("SELECT s FROM DefenseSchedule s WHERE " +
        "(:day IS NULL OR DAY(s.defenseDate) = :day) AND " +
        "(:month IS NULL OR MONTH(s.defenseDate) = :month) AND " +
        "(:year IS NULL OR YEAR(s.defenseDate) = :year) AND " +
        "(:room IS NULL OR :room = '' OR s.room LIKE %:room%)")
    List<DefenseSchedule> findByFilters(@Param("day") Integer day,
                                    @Param("month") Integer month, 
                                    @Param("year") Integer year, 
                                    @Param("room") String room);
}