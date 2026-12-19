package com.apnainsurance.entity;

import com.apnainsurance.enums.CustomerPolicyStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class CustomerPolicy {

    private Integer customerPolicyId;
    private Integer customerId;
    private Integer policyId;
    private String policyNumber;
    private LocalDate purchaseDate;
    private LocalDate expiryDate;
    private BigDecimal premiumPaid;
    private CustomerPolicyStatus status;
    private Customer customer;
    private Policy policy;

    public CustomerPolicy() {
    }

    public CustomerPolicy(Integer customerPolicyId, Integer customerId, Integer policyId,
                          String policyNumber, LocalDate purchaseDate, LocalDate expiryDate,
                          BigDecimal premiumPaid, CustomerPolicyStatus status) {
        this.customerPolicyId = customerPolicyId;
        this.customerId = customerId;
        this.policyId = policyId;
        this.policyNumber = policyNumber;
        this.purchaseDate = purchaseDate;
        this.expiryDate = expiryDate;
        this.premiumPaid = premiumPaid;
        this.status = status;
    }

    public Integer getCustomerPolicyId() { return customerPolicyId; }
    public void setCustomerPolicyId(Integer customerPolicyId) { this.customerPolicyId = customerPolicyId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public Integer getPolicyId() { return policyId; }
    public void setPolicyId(Integer policyId) { this.policyId = policyId; }
    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public BigDecimal getPremiumPaid() { return premiumPaid; }
    public void setPremiumPaid(BigDecimal premiumPaid) { this.premiumPaid = premiumPaid; }
    public CustomerPolicyStatus getStatus() { return status; }
    public void setStatus(CustomerPolicyStatus status) { this.status = status; }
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CustomerPolicy that)) return false;
        return Objects.equals(customerPolicyId, that.customerPolicyId) && Objects.equals(policyNumber, that.policyNumber);
    }

    @Override
    public int hashCode() { return Objects.hash(customerPolicyId, policyNumber); }

    @Override
    public String toString() {
        return "CustomerPolicy{customerPolicyId=" + customerPolicyId + ", customerId=" + customerId + ", policyId=" + policyId + ", policyNumber='" + policyNumber + "', status=" + status + '}';
    }
}
