package com.apnainsurance.dto.response;

import com.apnainsurance.enums.PaymentFrequency;
import com.apnainsurance.enums.PolicyStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PolicyResponseDTO {

    private Integer policyId;
    private Integer providerId;
    private String providerName;
    private Integer categoryId;
    private String categoryName;
    private String productCode;
    private String policyName;
    private BigDecimal coverageAmount;
    private BigDecimal minSumInsured;
    private BigDecimal maxSumInsured;
    private BigDecimal premiumAmount;
    private PaymentFrequency premiumPaymentFrequency;
    private Integer durationMonths;
    private Integer minAge;
    private Integer maxAge;
    private String description;
    private String eligibilityCriteria;
    private String keyBenefits;
    private String coverageDetails;
    private String exclusions;
    private String termsConditions;
    private PolicyStatus status;
    private LocalDateTime createdAt;

    public PolicyResponseDTO() {
    }

    public Integer getPolicyId() { return policyId; }
    public void setPolicyId(Integer policyId) { this.policyId = policyId; }
    public Integer getProviderId() { return providerId; }
    public void setProviderId(Integer providerId) { this.providerId = providerId; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }
    public BigDecimal getCoverageAmount() { return coverageAmount; }
    public void setCoverageAmount(BigDecimal coverageAmount) { this.coverageAmount = coverageAmount; }
    public BigDecimal getMinSumInsured() { return minSumInsured; }
    public void setMinSumInsured(BigDecimal minSumInsured) { this.minSumInsured = minSumInsured; }
    public BigDecimal getMaxSumInsured() { return maxSumInsured; }
    public void setMaxSumInsured(BigDecimal maxSumInsured) { this.maxSumInsured = maxSumInsured; }
    public BigDecimal getPremiumAmount() { return premiumAmount; }
    public void setPremiumAmount(BigDecimal premiumAmount) { this.premiumAmount = premiumAmount; }
    public PaymentFrequency getPremiumPaymentFrequency() { return premiumPaymentFrequency; }
    public void setPremiumPaymentFrequency(PaymentFrequency premiumPaymentFrequency) { this.premiumPaymentFrequency = premiumPaymentFrequency; }
    public Integer getDurationMonths() { return durationMonths; }
    public void setDurationMonths(Integer durationMonths) { this.durationMonths = durationMonths; }
    public Integer getMinAge() { return minAge; }
    public void setMinAge(Integer minAge) { this.minAge = minAge; }
    public Integer getMaxAge() { return maxAge; }
    public void setMaxAge(Integer maxAge) { this.maxAge = maxAge; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getEligibilityCriteria() { return eligibilityCriteria; }
    public void setEligibilityCriteria(String eligibilityCriteria) { this.eligibilityCriteria = eligibilityCriteria; }
    public String getKeyBenefits() { return keyBenefits; }
    public void setKeyBenefits(String keyBenefits) { this.keyBenefits = keyBenefits; }
    public String getCoverageDetails() { return coverageDetails; }
    public void setCoverageDetails(String coverageDetails) { this.coverageDetails = coverageDetails; }
    public String getExclusions() { return exclusions; }
    public void setExclusions(String exclusions) { this.exclusions = exclusions; }
    public String getTermsConditions() { return termsConditions; }
    public void setTermsConditions(String termsConditions) { this.termsConditions = termsConditions; }
    public PolicyStatus getStatus() { return status; }
    public void setStatus(PolicyStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
