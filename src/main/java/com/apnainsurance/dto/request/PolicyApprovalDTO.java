package com.apnainsurance.dto.request;

import com.apnainsurance.enums.PolicyStatus;
import jakarta.validation.constraints.NotNull;

public class PolicyApprovalDTO {

    @NotNull(message = "Policy status decision is required")
    private PolicyStatus decision;

    private String remarks;

    public PolicyApprovalDTO() {
    }

    public PolicyStatus getDecision() { return decision; }
    public void setDecision(PolicyStatus decision) { this.decision = decision; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
