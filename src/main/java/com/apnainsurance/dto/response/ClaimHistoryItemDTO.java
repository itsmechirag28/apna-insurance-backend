package com.apnainsurance.dto.response;

import com.apnainsurance.enums.ClaimStatus;
import java.time.LocalDateTime;

public class ClaimHistoryItemDTO {

    private Integer historyId;
    private ClaimStatus status;
    private String comments;
    private LocalDateTime updatedAt;

    public ClaimHistoryItemDTO() {
    }

    public ClaimHistoryItemDTO(Integer historyId, ClaimStatus status, String comments, LocalDateTime updatedAt) {
        this.historyId = historyId;
        this.status = status;
        this.comments = comments;
        this.updatedAt = updatedAt;
    }

    public Integer getHistoryId() { return historyId; }
    public void setHistoryId(Integer historyId) { this.historyId = historyId; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
