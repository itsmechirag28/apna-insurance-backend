package com.apnainsurance.dto.request;

import com.apnainsurance.enums.ApprovalStatus;
import jakarta.validation.constraints.NotNull;

public class ProviderApprovalDTO {

    @NotNull(message = "Approval decision is required (APPROVED or REJECTED)")
    private ApprovalStatus decision;

    private String rejectionReason;

    public ProviderApprovalDTO() {
    }

    public ProviderApprovalDTO(ApprovalStatus decision, String rejectionReason) {
        this.decision = decision;
        this.rejectionReason = rejectionReason;
    }

    public ApprovalStatus getDecision() { return decision; }
    public void setDecision(ApprovalStatus decision) { this.decision = decision; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
