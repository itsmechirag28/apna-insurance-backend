package com.apnainsurance.dto.request;

import com.apnainsurance.enums.ClaimStatus;
import jakarta.validation.constraints.NotNull;

public class ClaimStatusUpdateDTO {

    @NotNull(message = "New claim status is required")
    private ClaimStatus status;

    private String comments;

    public ClaimStatusUpdateDTO() {
    }

    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
}
