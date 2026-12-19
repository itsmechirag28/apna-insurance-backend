package com.apnainsurance.dto.response;

import com.apnainsurance.enums.ClaimStatus;
import com.apnainsurance.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ClaimResponseDTO {

    private Integer claimId;
    private Integer customerPolicyId;
    private String policyNumber;
    private String policyName;
    private Integer customerId;
    private String customerName;
    private String providerName;
    private String claimType;
    private LocalDate incidentDate;
    private BigDecimal claimAmount;
    private String description;
    private String providerRemarks;
    private LocalDateTime submissionDate;
    private ClaimStatus status;
    private PaymentStatus paymentStatus;
    private List<ClaimHistoryItemDTO> statusHistory = new ArrayList<>();
    private List<DocumentResponseDTO> documents = new ArrayList<>();

    public ClaimResponseDTO() {
    }

    public Integer getClaimId() { return claimId; }
    public void setClaimId(Integer claimId) { this.claimId = claimId; }
    public Integer getCustomerPolicyId() { return customerPolicyId; }
    public void setCustomerPolicyId(Integer customerPolicyId) { this.customerPolicyId = customerPolicyId; }
    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }
    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public String getClaimType() { return claimType; }
    public void setClaimType(String claimType) { this.claimType = claimType; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public void setIncidentDate(LocalDate incidentDate) { this.incidentDate = incidentDate; }
    public BigDecimal getClaimAmount() { return claimAmount; }
    public void setClaimAmount(BigDecimal claimAmount) { this.claimAmount = claimAmount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getProviderRemarks() { return providerRemarks; }
    public void setProviderRemarks(String providerRemarks) { this.providerRemarks = providerRemarks; }
    public LocalDateTime getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDateTime submissionDate) { this.submissionDate = submissionDate; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public List<ClaimHistoryItemDTO> getStatusHistory() { return statusHistory; }
    public void setStatusHistory(List<ClaimHistoryItemDTO> statusHistory) {
        this.statusHistory = statusHistory != null ? statusHistory : new ArrayList<>();
    }
    public List<DocumentResponseDTO> getDocuments() { return documents; }
    public void setDocuments(List<DocumentResponseDTO> documents) {
        this.documents = documents != null ? documents : new ArrayList<>();
    }
}
