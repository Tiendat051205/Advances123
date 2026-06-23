-- =========================================
-- DROP & CREATE DATABASE
-- =========================================
DROP DATABASE IF EXISTS quan_ly_de_tai_nghien_cuu;

CREATE DATABASE quan_ly_de_tai_nghien_cuu
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE quan_ly_de_tai_nghien_cuu;

-- =========================================
-- USERS
-- =========================================
CREATE TABLE users (
    user_id INT NOT NULL AUTO_INCREMENT,
    user_name VARCHAR(200) NOT NULL UNIQUE,
    user_password VARCHAR(200) NOT NULL,
    user_role ENUM('student','lecturer','admin') NOT NULL DEFAULT 'student',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active TINYINT(1) NOT NULL DEFAULT 1,

    CONSTRAINT pk_users PRIMARY KEY (user_id)
) ENGINE=InnoDB;

-- =========================================
-- STUDENT
-- =========================================
CREATE TABLE student (
    student_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL UNIQUE,

    full_name VARCHAR(200) NOT NULL,
    student_year YEAR NOT NULL,
    faculty VARCHAR(200) NOT NULL,
    university VARCHAR(200) NOT NULL,

    phone_number VARCHAR(15),
    date_of_birth DATE,
    address VARCHAR(300),

    CONSTRAINT pk_student PRIMARY KEY (student_id),

    CONSTRAINT fk_student_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
) ENGINE=InnoDB;

-- =========================================
-- LECTURER
-- =========================================
CREATE TABLE lecturer (
    lecturer_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL UNIQUE,

    full_name VARCHAR(200) NOT NULL,
    email VARCHAR(200) NOT NULL UNIQUE,

    academic_rank VARCHAR(100),
    department VARCHAR(200),
    phone_number VARCHAR(15),
    specialization VARCHAR(200),

    CONSTRAINT pk_lecturer PRIMARY KEY (lecturer_id),

    CONSTRAINT fk_lecturer_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
) ENGINE=InnoDB;

-- =========================================
-- ADMIN DEPARTMENT
-- =========================================
CREATE TABLE admin_department (
    department_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL UNIQUE,

    department_name VARCHAR(200) NOT NULL,
    email VARCHAR(200) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,

    address VARCHAR(300),
    established_year YEAR,
    descriptions TEXT,

    CONSTRAINT pk_admin_department PRIMARY KEY (department_id),

    CONSTRAINT fk_admin_department_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
) ENGINE=InnoDB;

-- =========================================
-- RESEARCH PROPOSAL 
-- =========================================
CREATE TABLE research_proposal (
    proposal_id INT NOT NULL AUTO_INCREMENT,

    student_id INT NOT NULL,
    lecturer_id INT NOT NULL,
    department_id INT NOT NULL,

    title VARCHAR(200) NOT NULL,

    objective TEXT NOT NULL,
    research_method TEXT NOT NULL,

    target_group VARCHAR(200),

    research_type VARCHAR(200) NOT NULL,
    faculty_department VARCHAR(200) NOT NULL,
    research_location VARCHAR(200),

    start_date DATE NOT NULL,
    end_date DATE NOT NULL,

    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    proposal_status ENUM(
        'Pending',
        'Approved',
        'Rejected'
    ) NOT NULL DEFAULT 'Pending',

    review_note TEXT,

    CONSTRAINT pk_research_proposal
        PRIMARY KEY (proposal_id),

    CONSTRAINT fk_proposal_student
        FOREIGN KEY (student_id)
        REFERENCES student(student_id),

    CONSTRAINT fk_proposal_lecturer
        FOREIGN KEY (lecturer_id)
        REFERENCES lecturer(lecturer_id),

    CONSTRAINT fk_proposal_department
        FOREIGN KEY (department_id)
        REFERENCES admin_department(department_id)
) ENGINE=InnoDB;

-- =========================================
-- DEFENSE SCHEDULE 
-- =========================================
CREATE TABLE defense_schedule (
    schedule_id INT AUTO_INCREMENT PRIMARY KEY,
    current_students INT DEFAULT 0,
    defense_date DATE,
    start_time TIME,
    end_time TIME,
    room VARCHAR(255),
    max_students INT,
    status VARCHAR(50),
    lecturer_id INT, 

    FOREIGN KEY (lecturer_id)
        REFERENCES lecturer(lecturer_id) 
) ENGINE=InnoDB;

-- =========================================
-- DEFENSE REGISTRATION 
-- =========================================
CREATE TABLE defense_registration (
    registration_id INT AUTO_INCREMENT PRIMARY KEY,

    student_id INT,  
    schedule_id INT,  
    proposal_id INT,  

    register_time DATETIME,
    status VARCHAR(50),

    FOREIGN KEY (student_id)
        REFERENCES student(student_id),

    FOREIGN KEY (schedule_id)
        REFERENCES defense_schedule(schedule_id),

    FOREIGN KEY (proposal_id)
        REFERENCES research_proposal(proposal_id) 
) ENGINE=InnoDB;

-- =========================================
-- THESIS_DOCUMENT
-- =========================================

CREATE TABLE thesis_document (
    document_id     INT PRIMARY KEY AUTO_INCREMENT,
    student_id      INT NOT NULL,
    proposal_id     INT NOT NULL,
    lecturer_id     INT NOT NULL,
    file_name       VARCHAR(255) NOT NULL,
    file_path       VARCHAR(500) NOT NULL,
    file_size       BIGINT,
    original_name   VARCHAR(255) NOT NULL,
    uploaded_at     DATETIME DEFAULT CURRENT_TIMESTAMP,
    submitted_at    DATETIME DEFAULT NULL,
    is_final        TINYINT(1) DEFAULT 0,
    notes           TEXT,
    
    CONSTRAINT fk_doc_student FOREIGN KEY (student_id) REFERENCES student(student_id),
    CONSTRAINT fk_doc_proposal FOREIGN KEY (proposal_id) REFERENCES research_proposal(proposal_id),
    CONSTRAINT fk_doc_lecturer FOREIGN KEY (lecturer_id) REFERENCES lecturer(lecturer_id)
) ENGINE=InnoDB;

-- =========================================
-- RECEIPT_DOCUMENT (GIẤY BIÊN NHẬN HỒ SƠ)
-- =========================================
CREATE TABLE receipt_document (
    receipt_id       INT PRIMARY KEY AUTO_INCREMENT,
    document_id      INT NOT NULL UNIQUE, -- Mỗi tài liệu luận văn chỉ có tối đa 1 giấy biên nhận
    department_id    INT NOT NULL,        -- Liên kết với phòng quản lý đào tạo xử lý
    
    receipt_code     VARCHAR(100) NOT NULL UNIQUE, -- Mã số biên nhận tự động sinh (Ví dụ: Số: .../GBN-TTHL)
    
    receiver_name    VARCHAR(200) NOT NULL,        -- Họ tên người tiếp nhận (User tự nhập tay trên form)
    receiver_role    VARCHAR(200) NOT NULL,        -- Chức vụ người tiếp nhận (Chọn từ bảng chọn dropdown)
    
    issued_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, -- Ngày hệ thống tự động ghi nhận khi phát hành
    file_path        VARCHAR(500),                 -- Đường dẫn lưu trữ tệp biên nhận điện tử (PDF/Ảnh) trên máy chủ
    status           VARCHAR(50) DEFAULT 'Issued', -- Trạng thái biên nhận (Ví dụ: Đã phát hành, Đã hủy)
    
    CONSTRAINT fk_receipt_document FOREIGN KEY (document_id) REFERENCES thesis_document(document_id),
    CONSTRAINT fk_receipt_department FOREIGN KEY (department_id) REFERENCES admin_department(department_id)
) ENGINE=InnoDB;

-- =========================================
-- SAMPLE USERS
-- =========================================
INSERT INTO users (
    user_id,
    user_name,
    user_password,
    user_role
)
VALUES
(1, 'nguyenvanan@gmail.com', '12345678', 'student'),
(2, 'tranthibinh@gmail.com', '12345678', 'student'),
(3, 'levancuong@gmail.com', '66668888', 'lecturer'),
(4, 'phamthidung@gmail.com', '66668888', 'lecturer'),
(5, 'phongqldt@gmail.com', '88888888', 'admin');

-- =========================================
-- SAMPLE STUDENTS
-- =========================================
INSERT INTO student (
    user_id,
    full_name,
    student_year,
    faculty,
    university,
    phone_number,
    date_of_birth,
    address
)
VALUES
(
    1,
    'Nguyễn Văn An',
    2022,
    'Công nghệ thông tin',
    'Đại học Bách Khoa Hà Nội',
    '0901234567',
    '2000-03-15',
    'Hà Nội'
),
(
    2,
    'Trần Thị Bình',
    2021,
    'Hệ thống thông tin',
    'Đại học Quốc gia Hà Nội',
    '0912345678',
    '1999-07-20',
    'Hà Nội'
);

-- =========================================
-- SAMPLE LECTURERS
-- =========================================
INSERT INTO lecturer (
    user_id,
    full_name,
    email,
    academic_rank,
    department,
    phone_number,
    specialization
)
VALUES
(
    3,
    'Lê Văn Cường',
    'lecuong@uni.edu.vn',
    'PGS.TS',
    'Khoa Công nghệ thông tin',
    '0923456789',
    'Trí tuệ nhân tạo'
),
(
    4,
    'Phạm Thị Dung',
    'ptdung@uni.edu.vn',
    'TS',
    'Khoa Hệ thống thông tin',
    '0934567890',
    'Cơ sở dữ liệu'
);

-- =========================================
-- SAMPLE ADMIN DEPARTMENT
-- =========================================
INSERT INTO admin_department (
    user_id,
    department_name,
    email,
    phone_number,
    address,
    established_year,
    descriptions
)
VALUES
(
    5,
    'Phòng Quản lý Đào tạo',
    'qldt@uni.edu.vn',
    '0244567890',
    'Tầng 2, Nhà A1, Đại học Bách Khoa Hà Nội',
    1956,
    'Quản lý đào tạo'
);

-- =========================================
-- SAMPLE RESEARCH PROPOSAL
-- =========================================
INSERT INTO research_proposal (
    student_id,
    lecturer_id,
    department_id,
    title,
    objective,
    research_method,
    target_group,
    research_type,
    faculty_department,
    research_location,
    start_date,
    end_date,
    proposal_status
)
VALUES
(
    1,
    1,
    1,
    'Ứng dụng AI trong quản lý học tập',
    'Nghiên cứu việc áp dụng AI hỗ trợ sinh viên',
    'Khảo sát và phân tích dữ liệu',
    'Sinh viên đại học',
    'Nghiên cứu ứng dụng',
    'Công nghệ thông tin',
    'Hà Nội',
    '2026-06-01',
    '2026-12-31',
    'Pending'
);

-- =========================================
-- TEST
-- =========================================
SELECT * FROM users;
SELECT * FROM student;
SELECT * FROM lecturer;
SELECT * FROM admin_department;
SELECT * FROM research_proposal;
