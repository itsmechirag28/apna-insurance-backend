package com.apnainsurance.dto.request;

import com.apnainsurance.enums.PaymentFrequency;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class PolicyRequestDTO {

    @NotBlank(message = "Product code is required")
    @Size(max = 30, message = "Product code cannot exceed 30 characters")
    private String productCode;

    @NotBlank(message = "Policy name is required")
    @Size(max = 100, message = "Policy name cannot exceed 100 characters")
    private String policyName;

    @NotNull(message = "Coverage amount is required")
    @DecimalMin(value = "1.00", message = "Coverage amount must be positive")
    private BigDecimal coverageAmount;

    @NotNull(message = "Minimum sum insured is required")
    @DecimalMin(value = "1.00", message = "Minimum sum insured must be positive")
    private BigDecimal minSumInsured;

    @NotNull(message = "Maximum sum insured is required")
    @DecimalMin(value = "1.00", message = "Maximum sum insured must be positive")
    private BigDecimal maxSumInsured;

    @NotNull(message = "Premium amount is required")
    @DecimalMin(value = "1.00", message = "Premium amount must be positive")
    private BigDecimal premiumAmount;

    @NotNull(message = "Premium payment frequency is required")
    private PaymentFrequency premiumPaymentFrequency;

    @NotNull(message = "Duration in months is required")
    @Min(value = 1, message = "Duration must be at least 1 month")
    private Integer durationMonths;

    @NotNull(message = "Minimum entry age is required")
    @Min(value = 18, message = "Minimum entry age for Life Insurance must be at least 18")
    private Integer minAge;

    @NotNull(message = "Maximum entry age is required")
    @Max(value = 100, message = "Maximum entry age cannot exceed 100")
    private Integer maxAge;

    private String description;
    private String eligibilityCriteria;
    private String keyBenefits;
    private String coverageDetails;
    private String exclusions;
    private String termsConditions;

    public PolicyRequestDTO() {
    }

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
}
