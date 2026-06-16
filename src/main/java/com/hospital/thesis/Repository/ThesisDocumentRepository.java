package com.hospital.thesis.Repository;

import com.hospital.thesis.entity.ThesisDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ThesisDocumentRepository extends JpaRepository<ThesisDocument, Integer> {
    // Lấy tất cả luận văn của một học viên
    List<ThesisDocument> findByStudent_StudentID(Integer studentID);
    
    // Lấy tất cả luận văn gửi cho một giảng viên
    List<ThesisDocument> findByLecturer_LecturerID(Integer lecturerID);
    
    // Lấy luận văn theo đề tài
    List<ThesisDocument> findByProposal_ProposalID(Integer proposalID);
    
    // Lấy luận văn cuối cùng (bản chính thức)
    List<ThesisDocument> findByProposal_ProposalIDAndIsFinalTrue(Integer proposalID);
}