package com.hospital.thesis.Repository;

import com.hospital.thesis.entity.ResearchProposal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ResearchProposalRepository extends JpaRepository<ResearchProposal, Integer> {
        List<ResearchProposal> findByStudent_StudentID(Integer studentID);

        List<ResearchProposal> findByStudent_StudentIDAndProposalStatus(Integer studentID,
                        ResearchProposal.ProposalStatus status);

        List<ResearchProposal> findByLecturer_LecturerID(Integer lecturerID);

        // Sử dụng trực tiếp Enum giúp câu lệnh JPQL ngắn gọn, tránh lỗi 500
        @Query("SELECT p FROM ResearchProposal p WHERE p.lecturer.lecturerID = :lecturerId " +
                        "AND (:proposalId IS NULL OR p.proposalID = :proposalId) " +
                        "AND (:studentName IS NULL OR :studentName = '' OR LOWER(p.student.fullName) LIKE LOWER(CONCAT('%', :studentName, '%'))) "
                        +
                        "AND (:status IS NULL OR p.proposalStatus = :status)")
        List<ResearchProposal> findByFilters(
                        @Param("lecturerId") Integer lecturerId,
                        @Param("proposalId") Integer proposalId,
                        @Param("studentName") String studentName,
                        @Param("status") ResearchProposal.ProposalStatus status);

        // Admin filter
        @Query("SELECT p FROM ResearchProposal p WHERE " +
                        "(:studentName IS NULL OR :studentName = '' OR LOWER(p.student.fullName) LIKE LOWER(CONCAT('%', :studentName, '%'))) AND "
                        +
                        "(:lecturerName IS NULL OR :lecturerName = '' OR LOWER(p.lecturer.fullName) LIKE LOWER(CONCAT('%', :lecturerName, '%'))) AND "
                        +
                        "(:status IS NULL OR p.proposalStatus = :status) AND " +
                        "(:originalStatus IS NULL OR p.originalDocumentStatus = :originalStatus)")
        List<ResearchProposal> findAdminProposalsByFilters(
                        @Param("studentName") String studentName,
                        @Param("lecturerName") String lecturerName,
                        @Param("status") ResearchProposal.ProposalStatus status,
                        @Param("originalStatus") ResearchProposal.OriginalDocumentStatus originalStatus,
                        org.springframework.data.domain.Sort sort);
}