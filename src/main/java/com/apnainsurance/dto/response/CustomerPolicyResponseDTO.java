package com.apnainsurance.dto.response;

import com.apnainsurance.enums.CustomerPolicyStatus;
import com.apnainsurance.enums.PaymentFrequency;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CustomerPolicyResponseDTO {

    private Integer customerPolicyId;
    private Integer customerId;
    private String customerName;
    private Integer policyId;
    private String productCode;
    private String policyName;
    private String providerName;
    private String policyNumber;
    private BigDecimal coverageAmount;
    private BigDecimal premiumAmount;
    private PaymentFrequency premiumPaymentFrequency;
    private LocalDate purchaseDate;
    private LocalDate expiryDate;
    private BigDecimal premiumPaid;
    private CustomerPolicyStatus status;

    public CustomerPolicyResponseDTO() {
    }

    public Integer getCustomerPolicyId() { return customerPolicyId; }
    public void setCustomerPolicyId(Integer customerPolicyId) { this.customerPolicyId = customerPolicyId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public Integer getPolicyId() { return policyId; }
    public void setPolicyId(Integer policyId) { this.policyId = policyId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }
    public BigDecimal getCoverageAmount() { return coverageAmount; }
    public void setCoverageAmount(BigDecimal coverageAmount) { this.coverageAmount = coverageAmount; }
    public BigDecimal getPremiumAmount() { return premiumAmount; }
    public void setPremiumAmount(BigDecimal premiumAmount) { this.premiumAmount = premiumAmount; }
    public PaymentFrequency getPremiumPaymentFrequency() { return premiumPaymentFrequency; }
    public void setPremiumPaymentFrequency(PaymentFrequency premiumPaymentFrequency) { this.premiumPaymentFrequency = premiumPaymentFrequency; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public BigDecimal getPremiumPaid() { return premiumPaid; }
    public void setPremiumPaid(BigDecimal premiumPaid) { this.premiumPaid = premiumPaid; }
    public CustomerPolicyStatus getStatus() { return status; }
    public void setStatus(CustomerPolicyStatus status) { this.status = status; }
}
