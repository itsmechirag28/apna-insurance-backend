package com.apnainsurance.entity;

import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;
import java.time.LocalDateTime;
import java.util.Objects;

public class User {

    private Integer userId;
    private String email;
    private String passwordHash;
    private UserRole role;
    private UserStatus status;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(Integer userId, String email, String passwordHash, UserRole role,
                UserStatus status, LocalDateTime createdAt) {
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return Objects.equals(userId, user.userId) && Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() { return Objects.hash(userId, email); }

    @Override
    public String toString() {
        return "User{userId=" + userId + ", email='" + email + "', role=" + role + ", status=" + status + ", createdAt=" + createdAt + '}';
    }
}
