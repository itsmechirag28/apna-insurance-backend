package com.apnainsurance.dto.response;

import com.apnainsurance.enums.ClaimStatus;
import com.apnainsurance.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ClaimTrackingResponseDTO {

    private Integer claimId;
    private String policyNumber;
    private String policyName;
    private String claimType;
    private BigDecimal claimAmount;
    private LocalDateTime submissionDate;
    private ClaimStatus currentStatus;
    private PaymentStatus paymentStatus;
    private List<ClaimHistoryItemDTO> milestones = new ArrayList<>();

    public ClaimTrackingResponseDTO() {
    }

    public Integer getClaimId() { return claimId; }
    public void setClaimId(Integer claimId) { this.claimId = claimId; }
    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }
    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }
    public String getClaimType() { return claimType; }
    public void setClaimType(String claimType) { this.claimType = claimType; }
    public BigDecimal getClaimAmount() { return claimAmount; }
    public void setClaimAmount(BigDecimal claimAmount) { this.claimAmount = claimAmount; }
    public LocalDateTime getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDateTime submissionDate) { this.submissionDate = submissionDate; }
    public ClaimStatus getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(ClaimStatus currentStatus) { this.currentStatus = currentStatus; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public List<ClaimHistoryItemDTO> getMilestones() { return milestones; }
    public void setMilestones(List<ClaimHistoryItemDTO> milestones) {
        this.milestones = milestones != null ? milestones : new ArrayList<>();
    }
}
