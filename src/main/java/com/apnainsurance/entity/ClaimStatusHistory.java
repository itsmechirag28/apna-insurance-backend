package com.apnainsurance.entity;

import com.apnainsurance.enums.ClaimStatus;
import java.time.LocalDateTime;
import java.util.Objects;

public class ClaimStatusHistory {

    private Integer historyId;
    private Integer claimId;
    private ClaimStatus status;
    private String comments;
    private LocalDateTime updatedAt;

    public ClaimStatusHistory() {
    }

    public ClaimStatusHistory(Integer historyId, Integer claimId, ClaimStatus status,
                              String comments, LocalDateTime updatedAt) {
        this.historyId = historyId;
        this.claimId = claimId;
        this.status = status;
        this.comments = comments;
        this.updatedAt = updatedAt;
    }

    public Integer getHistoryId() { return historyId; }
    public void setHistoryId(Integer historyId) { this.historyId = historyId; }
    public Integer getClaimId() { return claimId; }
    public void setClaimId(Integer claimId) { this.claimId = claimId; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ClaimStatusHistory that)) return false;
        return Objects.equals(historyId, that.historyId);
    }

    @Override
    public int hashCode() { return Objects.hash(historyId); }

    @Override
    public String toString() {
        return "ClaimStatusHistory{historyId=" + historyId + ", claimId=" + claimId + ", status=" + status + ", updatedAt=" + updatedAt + '}';
    }
}
