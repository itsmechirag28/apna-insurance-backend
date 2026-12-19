package com.apnainsurance.entity;

import com.apnainsurance.enums.ApplicationStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PolicyApplication {

    private Integer applicationId;
    private Integer customerId;
    private Integer policyId;
    private LocalDateTime applicationDate;
    private ApplicationStatus status;
    private String remarks;
    private Customer customer;
    private Policy policy;
    private List<Document> applicationDocuments = new ArrayList<>();

    public PolicyApplication() {
    }

    public PolicyApplication(Integer applicationId, Integer customerId, Integer policyId,
                             LocalDateTime applicationDate, ApplicationStatus status, String remarks) {
        this.applicationId = applicationId;
        this.customerId = customerId;
        this.policyId = policyId;
        this.applicationDate = applicationDate;
        this.status = status;
        this.remarks = remarks;
    }

    public Integer getApplicationId() { return applicationId; }
    public void setApplicationId(Integer applicationId) { this.applicationId = applicationId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public Integer getPolicyId() { return policyId; }
    public void setPolicyId(Integer policyId) { this.policyId = policyId; }
    public LocalDateTime getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDateTime applicationDate) { this.applicationDate = applicationDate; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (customer != null && customer.getCustomerId() != null) {
            this.customerId = customer.getCustomerId();
        }
    }
    public Policy getPolicy() { return policy; }
    public void setPolicy(Policy policy) {
        this.policy = policy;
        if (policy != null && policy.getPolicyId() != null) {
            this.policyId = policy.getPolicyId();
        }
    }
    public List<Document> getApplicationDocuments() { return applicationDocuments; }
    public void setApplicationDocuments(List<Document> applicationDocuments) {
        this.applicationDocuments = applicationDocuments != null ? applicationDocuments : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PolicyApplication that)) return false;
        return Objects.equals(applicationId, that.applicationId);
    }

    @Override
    public int hashCode() { return Objects.hash(applicationId); }

    @Override
    public String toString() {
        return "PolicyApplication{applicationId=" + applicationId + ", customerId=" + customerId + ", policyId=" + policyId + ", status=" + status + '}';
    }
}
