package com.apnainsurance.dto.response;

import com.apnainsurance.enums.RenewalStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RenewalResponseDTO {

    private Integer renewalId;
    private Integer customerPolicyId;
    private String policyNumber;
    private String policyName;
    private Integer customerId;
    private String customerName;
    private LocalDate currentExpiryDate;
    private BigDecimal renewalPremium;
    private LocalDate renewalDate;
    private RenewalStatus status;
    private String remarks;

    public RenewalResponseDTO() {
    }

    public Integer getRenewalId() { return renewalId; }
    public void setRenewalId(Integer renewalId) { this.renewalId = renewalId; }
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
    public LocalDate getCurrentExpiryDate() { return currentExpiryDate; }
    public void setCurrentExpiryDate(LocalDate currentExpiryDate) { this.currentExpiryDate = currentExpiryDate; }
    public BigDecimal getRenewalPremium() { return renewalPremium; }
    public void setRenewalPremium(BigDecimal renewalPremium) { this.renewalPremium = renewalPremium; }
    public LocalDate getRenewalDate() { return renewalDate; }
    public void setRenewalDate(LocalDate renewalDate) { this.renewalDate = renewalDate; }
    public RenewalStatus getStatus() { return status; }
    public void setStatus(RenewalStatus status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
