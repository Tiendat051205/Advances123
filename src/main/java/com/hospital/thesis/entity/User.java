// package com.hospital.thesis.entity;

// import jakarta.persistence.*;
// import java.time.LocalDateTime;

// @Entity
// @Table(name = "Users")
// public class User {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     @Column(name = "UserID")
//     private Integer userID;

//     @Column(name = "UserName", unique = true, nullable = false)
//     private String userName;

//     @Column(name = "UserPassword", nullable = false)
//     private String userPassword;

//     @Enumerated(EnumType.STRING)
//     @Column(name = "UserRole")
//     private Role userRole;

//     @Column(name = "CreatedAt")
//     private LocalDateTime createdAt;

//     @Column(name = "IsActive")
//     private Boolean isActive;

//     public enum Role {
//         student,
//         lecturer,
//         admin
//     }

//     // Getter & Setter

//     public Integer getUserID() {
//         return userID;
//     }

//     public void setUserID(Integer userID) {
//         this.userID = userID;
//     }

//     public String getUserName() {
//         return userName;
//     }

//     public void setUserName(String userName) {
//         this.userName = userName;
//     }

//     public String getUserPassword() {
//         return userPassword;
//     }

//     public void setUserPassword(String userPassword) {
//         this.userPassword = userPassword;
//     }

//     public Role getUserRole() {
//         return userRole;
//     }

//     public void setUserRole(Role userRole) {
//         this.userRole = userRole;
//     }

//     public LocalDateTime getCreatedAt() {
//         return createdAt;
//     }

//     public void setCreatedAt(LocalDateTime createdAt) {
//         this.createdAt = createdAt;
//     }

//     public Boolean getIsActive() {
//         return isActive;
//     }

//     public void setIsActive(Boolean active) {
//         isActive = active;
//     }
// }

package com.hospital.thesis.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")  // ← Đổi từ "Users" thành "users"
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")      // ← Đổi từ "UserID" thành "user_id"
    private Integer userID;

    @Column(name = "user_name")     // ← Đổi từ "UserName" thành "user_name"
    private String userName;

    @Column(name = "user_password") // ← Đổi từ "UserPassword" thành "user_password"
    private String userPassword;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role")     // ← Đổi từ "UserRole" thành "user_role"
    private Role userRole;

    @Column(name = "created_at")    // ← Đổi từ "CreatedAt" thành "created_at"
    private LocalDateTime createdAt;

    @Column(name = "is_active")     // ← Đổi từ "IsActive" thành "is_active"
    private Boolean isActive;

    public enum Role {
        student, lecturer, admin
    }

    // Getter & Setter (giữ nguyên)
    public Integer getUserID() { return userID; }
    public void setUserID(Integer userID) { this.userID = userID; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getUserPassword() { return userPassword; }
    public void setUserPassword(String userPassword) { this.userPassword = userPassword; }
    public Role getUserRole() { return userRole; }
    public void setUserRole(Role userRole) { this.userRole = userRole; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}