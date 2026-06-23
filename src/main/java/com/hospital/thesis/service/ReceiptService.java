package com.hospital.thesis.service;

import com.hospital.thesis.Repository.ReceiptDocumentRepository;
import com.hospital.thesis.Repository.ThesisDocumentRepository;
import com.hospital.thesis.entity.AdminDepartment;
import com.hospital.thesis.entity.ReceiptDocument;
import com.hospital.thesis.entity.ThesisDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReceiptService {

    @Autowired
    private ReceiptDocumentRepository receiptDocumentRepository;

    @Autowired
    private ThesisDocumentRepository thesisDocumentRepository;

    @Transactional
    public void createAndSendReceipt(Integer documentId, String receiverName, String receiverRole,
            AdminDepartment adminDept) {
        // 1. Kiểm tra sự tồn tại của luận văn
        ThesisDocument doc = thesisDocumentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin luận văn được chọn."));

        // 2. Kiểm tra xem luận văn này đã có biên nhận hay chưa
        if (receiptDocumentRepository.findByThesisDocument_DocumentId(documentId).isPresent()) {
            throw new RuntimeException("Luận văn này đã được cấp giấy biên nhận hồ sơ từ trước.");
        }

        // Lấy ID lớn nhất hiện tại, nếu bảng chưa có gì thì trả về 0 và cộng thêm 1
        Integer nextId = receiptDocumentRepository.findMaxReceiptId() + 1;

        // 3. Tạo mới thực thể Biên nhận
        ReceiptDocument receipt = new ReceiptDocument();
        receipt.setThesisDocument(doc);
        receipt.setAdminDepartment(adminDept);
        receipt.setReceiverName(receiverName);
        receipt.setReceiverRole(receiverRole);
        receipt.setIssuedAt(LocalDateTime.now());
        receipt.setStatus("Issued");

        // Định dạng mã số biên nhận tự động: Số: [ID]/GBN-TTHL

        receipt.setReceiptCode(nextId + "/GBN-TTHL");
        receiptDocumentRepository.save(receipt);

        // 4. Cập nhật ghi chú của luận văn để đánh dấu đã biên nhận (dùng điều khiển
        // ẩn/hiện nút hiển thị frontend)
        doc.setNotes("Đã gửi biên nhận");
        thesisDocumentRepository.save(doc);
    }
}