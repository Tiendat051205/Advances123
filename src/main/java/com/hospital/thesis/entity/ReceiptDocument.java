package com.hospital.thesis.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "receipt_document")
public class ReceiptDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "receipt_id")
    private Integer receiptId;

    @OneToOne
    @JoinColumn(name = "document_id", nullable = false)
    private ThesisDocument thesisDocument;

    @ManyToOne
    @JoinColumn(name = "department_id", nullable = false)
    private AdminDepartment adminDepartment;

    @Column(name = "receipt_code", unique = true)
    private String receiptCode;

    @Column(name = "receiver_name", nullable = false)
    private String receiverName;

    @Column(name = "receiver_role", nullable = false)
    private String receiverRole;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt = LocalDateTime.now();

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "status")
    private String status = "Issued";

    // Getters & Setters
    public Integer getReceiptId() { return receiptId; }
    public void setReceiptId(Integer receiptId) { this.receiptId = receiptId; }

    public ThesisDocument getThesisDocument() { return thesisDocument; }
    public void setThesisDocument(ThesisDocument thesisDocument) { this.thesisDocument = thesisDocument; }

    public AdminDepartment getAdminDepartment() { return adminDepartment; }
    public void setAdminDepartment(AdminDepartment adminDepartment) { this.adminDepartment = adminDepartment; }

    public String getReceiptCode() { return receiptCode; }
    public void setReceiptCode(String receiptCode) { this.receiptCode = receiptCode; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getReceiverRole() { return receiverRole; }
    public void setReceiverRole(String receiverRole) { this.receiverRole = receiverRole; }

    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
