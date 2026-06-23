package com.hospital.thesis.Repository;

import com.hospital.thesis.entity.ThesisDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph; 
import java.util.List;

public interface ThesisDocumentRepository extends JpaRepository<ThesisDocument, Integer> {
    
    @Query("SELECT t FROM ThesisDocument t LEFT JOIN FETCH t.student LEFT JOIN FETCH t.proposal LEFT JOIN FETCH t.lecturer WHERE t.lecturer.lecturerID = :id")
    List<ThesisDocument> findByLecturer_LecturerID(@Param("id") Integer lecturerID);
    
    // Sửa phương thức này
    @Query("SELECT t FROM ThesisDocument t LEFT JOIN FETCH t.student LEFT JOIN FETCH t.proposal LEFT JOIN FETCH t.lecturer WHERE t.student.studentID = :id")
    List<ThesisDocument> findByStudent_StudentID(@Param("id") Integer studentID);
    
    // Sửa phương thức này
    @Query("SELECT t FROM ThesisDocument t LEFT JOIN FETCH t.student LEFT JOIN FETCH t.proposal LEFT JOIN FETCH t.lecturer WHERE t.proposal.proposalID = :id")
    List<ThesisDocument> findByProposal_ProposalID(@Param("id") Integer proposalID);
}