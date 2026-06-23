package com.hospital.thesis.Repository;

import org.springframework.data.repository.query.Param;
import java.util.List;
import com.hospital.thesis.entity.ReceiptDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ReceiptDocumentRepository extends JpaRepository<ReceiptDocument, Integer> {
    @Query("SELECT COALESCE(MAX(r.receiptId), 0) FROM ReceiptDocument r")
    Integer findMaxReceiptId();

    // Tìm kiếm biên nhận theo Document ID của Luận văn
    Optional<ReceiptDocument> findByThesisDocument_DocumentId(Integer documentId);

    // Lấy danh sách biên nhận thuộc về một học viên cụ thể
    @Query("SELECT r FROM ReceiptDocument r WHERE r.thesisDocument.student.studentID = :studentId")
    List<ReceiptDocument> findByStudentId(@Param("studentId") Integer studentId);
}