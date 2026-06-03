package com.hospital.thesis.Repository;

import com.hospital.thesis.entity.AdminDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdminDepartmentRepository extends JpaRepository<AdminDepartment, Integer> {
    Optional<AdminDepartment> findByUser_UserID(Integer userID);
}
