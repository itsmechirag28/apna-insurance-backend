package com.apnainsurance.entity.view;

import com.apnainsurance.enums.ClaimStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ClaimTrackingView {

    private Integer claimId;
    private String policyNumber;
    private String claimType;
    private BigDecimal claimAmount;
    private LocalDateTime submissionDate;
    private ClaimStatus status;

    public ClaimTrackingView() {
    }

    public Integer getClaimId() { return claimId; }
    public void setClaimId(Integer claimId) { this.claimId = claimId; }
    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }
    public String getClaimType() { return claimType; }
    public void setClaimType(String claimType) { this.claimType = claimType; }
    public BigDecimal getClaimAmount() { return claimAmount; }
    public void setClaimAmount(BigDecimal claimAmount) { this.claimAmount = claimAmount; }
    public LocalDateTime getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDateTime submissionDate) { this.submissionDate = submissionDate; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
}
