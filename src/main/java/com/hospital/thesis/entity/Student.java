// package com.hospital.thesis.entity;

// import jakarta.persistence.*;
// import java.time.LocalDate;

// @Entity
// @Table(name = "Student")
// public class Student {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     @Column(name = "StudentID")
//     private Integer studentID;

//     @OneToOne
//     @JoinColumn(name = "UserID")
//     private User user;

//     @Column(name = "FullName")
//     private String fullName;

//     @Column(name = "StudentYear")
//     private Integer studentYear;

//     @Column(name = "Faculty")
//     private String faculty;

//     @Column(name = "University")
//     private String university;

//     @Column(name = "PhoneNumber")
//     private String phoneNumber;

//     @Column(name = "DateOfBirth")
//     private LocalDate dateOfBirth;

//     @Column(name = "Address")
//     private String address;

// // Getters and Setters
// public Integer getStudentID() {
//         return studentID;
//     }

//     public void setStudentID(Integer studentID) {
//         this.studentID = studentID;
//     }

//     public User getUser() {
//         return user;
//     }

//     public void setUser(User user) {
//         this.user = user;
//     }

//     public String getFullName() {
//         return fullName;
//     }

//     public void setFullName(String fullName) {
//         this.fullName = fullName;
//     }

//     public Integer getStudentYear() {
//         return studentYear;
//     }

//     public void setStudentYear(Integer studentYear) {
//         this.studentYear = studentYear;
//     }

//     public String getFaculty() {
//         return faculty;
//     }

//     public void setFaculty(String faculty) {
//         this.faculty = faculty;
//     }

//     public String getUniversity() {
//         return university;
//     }

//     public void setUniversity(String university) {
//         this.university = university;
//     }

//     public String getPhoneNumber() {
//         return phoneNumber;
//     }

//     public void setPhoneNumber(String phoneNumber) {
//         this.phoneNumber = phoneNumber;
//     }

//     public LocalDate getDateOfBirth() {
//         return dateOfBirth;
//     }

//     public void setDateOfBirth(LocalDate dateOfBirth) {
//         this.dateOfBirth = dateOfBirth;
//     }

//     public String getAddress() {
//         return address;
//     }

//     public void setAddress(String address) {
//         this.address = address;
//     }
// }

package com.hospital.thesis.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "student")  // ← Đổi từ "Student" thành "student"
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")    // ← Đổi từ "StudentID" thành "student_id"
    private Integer studentID;

    @OneToOne
    @JoinColumn(name = "user_id")   // ← Đổi từ "UserID" thành "user_id"
    private User user;

    @Column(name = "full_name")     // ← Đổi từ "FullName" thành "full_name"
    private String fullName;

    @Column(name = "student_year")  // ← Đổi từ "StudentYear" thành "student_year"
    private Integer studentYear;

    @Column(name = "faculty")
    private String faculty;

    @Column(name = "university")
    private String university;

    @Column(name = "phone_number")  // ← Đổi từ "PhoneNumber" thành "phone_number"
    private String phoneNumber;

    @Column(name = "date_of_birth") // ← Đổi từ "DateOfBirth" thành "date_of_birth"
    private LocalDate dateOfBirth;

    @Column(name = "address")
    private String address;

    // Getter & Setter (giữ nguyên nội dung)
    public Integer getStudentID() { return studentID; }
    public void setStudentID(Integer studentID) { this.studentID = studentID; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Integer getStudentYear() { return studentYear; }
    public void setStudentYear(Integer studentYear) { this.studentYear = studentYear; }
    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }
    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}