package com.hospital.thesis.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="defense_registration")
public class DefenseRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer registrationId;

    @ManyToOne
    @JoinColumn(name="student_id")
    private Student student;

    @ManyToOne
    @JoinColumn(name="schedule_id")
    private DefenseSchedule schedule;

    @ManyToOne
    @JoinColumn(name="proposalid")
    private ResearchProposal proposal;

    private LocalDateTime registerTime;

    private String status;

    // Getter Setter
    public Integer getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(Integer registrationId) {
        this.registrationId = registrationId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public DefenseSchedule getSchedule() {
        return schedule;
    }

    public void setSchedule(DefenseSchedule schedule) {
        this.schedule = schedule;
    }

    public ResearchProposal getProposal() {
        return proposal;
    }

    public void setProposal(ResearchProposal proposal) {
        this.proposal = proposal;
    }

    public LocalDateTime getRegisterTime() {
        return registerTime;
    }

    public void setRegisterTime(LocalDateTime registerTime) {
        this.registerTime = registerTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}