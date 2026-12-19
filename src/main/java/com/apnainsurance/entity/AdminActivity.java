package com.apnainsurance.entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class AdminActivity {

    private Integer activityId;
    private Integer adminUserId;
    private String activityDescription;
    private LocalDateTime activityTime;
    private User adminUser;

    public AdminActivity() {
    }

    public AdminActivity(Integer activityId, Integer adminUserId,
                         String activityDescription, LocalDateTime activityTime) {
        this.activityId = activityId;
        this.adminUserId = adminUserId;
        this.activityDescription = activityDescription;
        this.activityTime = activityTime;
    }

    public Integer getActivityId() { return activityId; }
    public void setActivityId(Integer activityId) { this.activityId = activityId; }
    public Integer getAdminUserId() { return adminUserId; }
    public void setAdminUserId(Integer adminUserId) { this.adminUserId = adminUserId; }
    public String getActivityDescription() { return activityDescription; }
    public void setActivityDescription(String activityDescription) { this.activityDescription = activityDescription; }
    public LocalDateTime getActivityTime() { return activityTime; }
    public void setActivityTime(LocalDateTime activityTime) { this.activityTime = activityTime; }
    public User getAdminUser() { return adminUser; }
    public void setAdminUser(User adminUser) {
        this.adminUser = adminUser;
        if (adminUser != null && adminUser.getUserId() != null) {
            this.adminUserId = adminUser.getUserId();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AdminActivity that)) return false;
        return Objects.equals(activityId, that.activityId);
    }

    @Override
    public int hashCode() { return Objects.hash(activityId); }
}
