// package com.hospital.thesis.entity;

// import jakarta.persistence.*;

// @Entity
// @Table(name = "Lecturer")
// public class Lecturer {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     @Column(name = "LecturerID")
//     private Integer lecturerID;

//     @OneToOne
//     @JoinColumn(name = "UserID")
//     private User user;

//     @Column(name = "FullName")
//     private String fullName;

//     @Column(name = "Email")
//     private String email;

//     @Column(name = "AcademicRank")
//     private String academicRank;

//     @Column(name = "Department")
//     private String department;

//     @Column(name = "PhoneNumber")
//     private String phoneNumber;

//     @Column(name = "Specialization")
//     private String specialization;

//     // Getter & Setter
//     // @Table(name = "Lecturer")
//     // public class Lecturer {

//     // @Id
//     // @GeneratedValue(strategy = GenerationType.IDENTITY)
//     // @Column(name = "lecturer_id")
//     // private Integer lecturerID;

//     // @OneToOne
//     // @JoinColumn(name = "user_id")
//     // private User user;

//     // @Column(name = "full_name")
//     // private String fullName;

//     // @Column(name = "email")
//     // private String email;

//     // @Column(name = "academic_rank")
//     // private String academicRank;

//     // @Column(name = "department")
//     // private String department;

//     // @Column(name = "phone_number")
//     // private String phoneNumber;

//     // @Column(name = "specialization")
//     // private String specialization;


//     public Integer getLecturerID() {
//         return lecturerID;
//     }

//     public void setLecturerID(Integer lecturerID) {
//         this.lecturerID = lecturerID;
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

//     public String getEmail() {
//         return email;
//     }

//     public void setEmail(String email) {
//         this.email = email;
//     }

//     public String getAcademicRank() {
//         return academicRank;
//     }

//     public void setAcademicRank(String academicRank) {
//         this.academicRank = academicRank;
//     }

//     public String getDepartment() {
//         return department;
//     }

//     public void setDepartment(String department) {
//         this.department = department;
//     }

//     public String getPhoneNumber() {
//         return phoneNumber;
//     }

//     public void setPhoneNumber(String phoneNumber) {
//         this.phoneNumber = phoneNumber;
//     }

//     public String getSpecialization() {
//         return specialization;
//     }

//     public void setSpecialization(String specialization) {
//         this.specialization = specialization;
//     }
// }

package com.hospital.thesis.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "lecturer")  // ← Đổi từ "Lecturer" thành "lecturer"
public class Lecturer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lecturer_id")   // ← Đổi từ "LecturerID" thành "lecturer_id"
    private Integer lecturerID;

    @OneToOne
    @JoinColumn(name = "user_id")   // ← Đổi từ "UserID" thành "user_id"
    private User user;

    @Column(name = "full_name")     // ← Đổi từ "FullName" thành "full_name"
    private String fullName;

    @Column(name = "email")
    private String email;

    @Column(name = "academic_rank") // ← Đổi từ "AcademicRank" thành "academic_rank"
    private String academicRank;

    @Column(name = "department")
    private String department;

    @Column(name = "phone_number")  // ← Đổi từ "PhoneNumber" thành "phone_number"
    private String phoneNumber;

    @Column(name = "specialization")
    private String specialization;

    // Getter & Setter
    public Integer getLecturerID() { return lecturerID; }
    public void setLecturerID(Integer lecturerID) { this.lecturerID = lecturerID; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAcademicRank() { return academicRank; }
    public void setAcademicRank(String academicRank) { this.academicRank = academicRank; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
}