package com.apnainsurance.entity;

import com.apnainsurance.enums.ClaimStatus;
import com.apnainsurance.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Claim {

    private Integer claimId;
    private Integer customerPolicyId;
    private String claimType;
    private LocalDate incidentDate;
    private BigDecimal claimAmount;
    private String description;
    private String providerRemarks;
    private LocalDateTime submissionDate;
    private ClaimStatus status;
    private PaymentStatus paymentStatus;
    private CustomerPolicy customerPolicy;
    private List<ClaimStatusHistory> statusHistory = new ArrayList<>();
    private List<Document> claimDocuments = new ArrayList<>();

    public Claim() {
    }

    public Claim(Integer claimId, Integer customerPolicyId, String claimType,
                 LocalDate incidentDate, BigDecimal claimAmount, String description,
                 String providerRemarks, LocalDateTime submissionDate,
                 ClaimStatus status, PaymentStatus paymentStatus) {
        this.claimId = claimId;
        this.customerPolicyId = customerPolicyId;
        this.claimType = claimType;
        this.incidentDate = incidentDate;
        this.claimAmount = claimAmount;
        this.description = description;
        this.providerRemarks = providerRemarks;
        this.submissionDate = submissionDate;
        this.status = status;
        this.paymentStatus = paymentStatus;
    }

    public Integer getClaimId() { return claimId; }
    public void setClaimId(Integer claimId) { this.claimId = claimId; }
    public Integer getCustomerPolicyId() { return customerPolicyId; }
    public void setCustomerPolicyId(Integer customerPolicyId) { this.customerPolicyId = customerPolicyId; }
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
    public CustomerPolicy getCustomerPolicy() { return customerPolicy; }
    public void setCustomerPolicy(CustomerPolicy customerPolicy) {
        this.customerPolicy = customerPolicy;
        if (customerPolicy != null && customerPolicy.getCustomerPolicyId() != null) {
            this.customerPolicyId = customerPolicy.getCustomerPolicyId();
        }
    }
    public List<ClaimStatusHistory> getStatusHistory() { return statusHistory; }
    public void setStatusHistory(List<ClaimStatusHistory> statusHistory) {
        this.statusHistory = statusHistory != null ? statusHistory : new ArrayList<>();
    }
    public List<Document> getClaimDocuments() { return claimDocuments; }
    public void setClaimDocuments(List<Document> claimDocuments) {
        this.claimDocuments = claimDocuments != null ? claimDocuments : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Claim claim)) return false;
        return Objects.equals(claimId, claim.claimId);
    }

    @Override
    public int hashCode() { return Objects.hash(claimId); }

    @Override
    public String toString() {
        return "Claim{claimId=" + claimId + ", customerPolicyId=" + customerPolicyId + ", claimType='" + claimType + "', claimAmount=" + claimAmount + ", status=" + status + '}';
    }
}
