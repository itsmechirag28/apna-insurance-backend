package com.apnainsurance.dto.request;

import com.apnainsurance.enums.RenewalStatus;
import jakarta.validation.constraints.NotNull;

public class RenewalDecisionDTO {

    @NotNull(message = "Renewal decision is required (APPROVED or REJECTED)")
    private RenewalStatus decision;

    private String remarks;

    public RenewalDecisionDTO() {
    }

    public RenewalStatus getDecision() { return decision; }
    public void setDecision(RenewalStatus decision) { this.decision = decision; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
