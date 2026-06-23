package com.hospital.thesis.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    public String saveFile(MultipartFile file, Integer studentId, String studentName, Integer proposalId) throws IOException {
        // 1. Chuyển đổi đường dẫn tương đối từ properties thành tuyệt đối dựa trên thư mục chạy dự án
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        
        // 2. Tạo thư mục tự động nếu hệ thống chưa tồn tại folder này
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 3. Chuẩn hóa tên học viên (Xóa dấu tiếng Việt, loại bỏ khoảng trắng)
        String safeStudentName = removeAccent(studentName).replaceAll("\\s+", "");

        // 4. Tạo tên file duy nhất có chứa tên học viên
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        // Ví dụ tên file: thesis_15_NguyenHuuManh_42_20260623_233015.pdf
        String fileName = "thesis_" + studentId + "_" + safeStudentName + "_" + proposalId + "_" + timestamp + ".pdf";
        
        // 5. Định vị tệp tin và thực hiện sao chép đè nếu trùng tên
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // 6. Trả về chuỗi đường dẫn tuyệt đối động để lưu vào cơ sở dữ liệu
        return filePath.toString();
    }

    /**
     * Hàm tiện ích giúp xóa dấu tiếng Việt chuẩn xác
     */
    private String removeAccent(String src) {
        if (src == null) return "Unknown";
        String nfdFormatedString = Normalizer.normalize(src, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        return pattern.matcher(nfdFormatedString).replaceAll("").toLowerCase().replace('đ', 'd');
    }
}