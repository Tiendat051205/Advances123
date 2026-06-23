package com.hospital.thesis.Repository;
import java.util.List;
import java.util.Optional;

import com.hospital.thesis.entity.Lecturer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LecturerRepository extends JpaRepository<Lecturer, Integer> {
    List<Lecturer> findByFullNameContaining(String fullName);
    Optional<Lecturer> findByUser_UserID(Integer userID);
}