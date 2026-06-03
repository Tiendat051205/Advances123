// package com.hospital.thesis.entity;

// import jakarta.persistence.*;

// @Entity
// @Table(name = "Admin_Department")
// public class AdminDepartment {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     @Column(name = "DepartmentID")
//     private Integer departmentID;

//     @OneToOne
//     @JoinColumn(name = "UserID")
//     private User user;

//     @Column(name = "DepartmentName")
//     private String departmentName;

//     @Column(name = "Email")
//     private String email;

//     @Column(name = "PhoneNumber")
//     private String phoneNumber;

//     @Column(name = "Address")
//     private String address;

//     @Column(name = "EstablishedYear")
//     private Integer establishedYear;

//     @Column(name = "Descriptions")
//     private String descriptions;

//     // Getter & Setter

//     public Integer getDepartmentID() {
//         return departmentID;
//     }

//     public void setDepartmentID(Integer departmentID) {
//         this.departmentID = departmentID;
//     }

//     public User getUser() {
//         return user;
//     }

//     public void setUser(User user) {
//         this.user = user;
//     }

//     public String getDepartmentName() {
//         return departmentName;
//     }

//     public void setDepartmentName(String departmentName) {
//         this.departmentName = departmentName;
//     }

//     public String getEmail() {
//         return email;
//     }

//     public void setEmail(String email) {
//         this.email = email;
//     }

//     public String getPhoneNumber() {
//         return phoneNumber;
//     }

//     public void setPhoneNumber(String phoneNumber) {
//         this.phoneNumber = phoneNumber;
//     }

//     public String getAddress() {
//         return address;
//     }

//     public void setAddress(String address) {
//         this.address = address;
//     }

//     public Integer getEstablishedYear() {
//         return establishedYear;
//     }

//     public void setEstablishedYear(Integer establishedYear) {
//         this.establishedYear = establishedYear;
//     }

//     public String getDescriptions() {
//         return descriptions;
//     }

//     public void setDescriptions(String descriptions) {
//         this.descriptions = descriptions;
//     }
// }

package com.hospital.thesis.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "admin_department")  // ← Đổi thành "admin_department"
public class AdminDepartment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "department_id")  // ← Đổi thành "department_id"
    private Integer departmentID;

    @OneToOne
    @JoinColumn(name = "user_id")    // ← Đổi thành "user_id"
    private User user;

    @Column(name = "department_name") // ← Đổi thành "department_name"
    private String departmentName;

    @Column(name = "email")
    private String email;

    @Column(name = "phone_number")   // ← Đổi thành "phone_number"
    private String phoneNumber;

    @Column(name = "address")
    private String address;

    @Column(name = "established_year")
    private Integer establishedYear;

    @Column(name = "descriptions")
    private String descriptions;

    // Getter & Setter (giữ nguyên logic)
}