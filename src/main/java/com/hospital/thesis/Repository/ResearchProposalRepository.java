package com.hospital.thesis.Repository;

import com.hospital.thesis.entity.ResearchProposal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResearchProposalRepository extends JpaRepository<ResearchProposal, Integer> {
    List<ResearchProposal> findByStudent_StudentID(Integer studentID);
    List<ResearchProposal> findByStudent_StudentIDAndProposalStatus(Integer studentID, 
                                                                     ResearchProposal.ProposalStatus status);
    List<ResearchProposal> findByLecturer_LecturerID(Integer lecturerID);
}