package com.apnainsurance.entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class Notification {

    private Integer notificationId;
    private Integer userId;
    private String title;
    private String message;
    private Boolean isRead;
    private LocalDateTime createdAt;
    private User user;

    public Notification() {
        this.isRead = false;
    }

    public Notification(Integer notificationId, Integer userId, String title,
                        String message, Boolean isRead, LocalDateTime createdAt) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.isRead = isRead != null ? isRead : false;
        this.createdAt = createdAt;
    }

    public Integer getNotificationId() { return notificationId; }
    public void setNotificationId(Integer notificationId) { this.notificationId = notificationId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public User getUser() { return user; }
    public void setUser(User user) {
        this.user = user;
        if (user != null && user.getUserId() != null) {
            this.userId = user.getUserId();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Notification that)) return false;
        return Objects.equals(notificationId, that.notificationId);
    }

    @Override
    public int hashCode() { return Objects.hash(notificationId); }
}
