package com.apnainsurance.dto.response;

import java.math.BigDecimal;

public class RecommendationResponseDTO {

    private Integer recommendationId;
    private Integer customerId;
    private Integer policyId;
    private String productCode;
    private String policyName;
    private String providerName;
    private BigDecimal coverageAmount;
    private BigDecimal premiumAmount;
    private String recommendationReason;

    public RecommendationResponseDTO() {
    }

    public Integer getRecommendationId() { return recommendationId; }
    public void setRecommendationId(Integer recommendationId) { this.recommendationId = recommendationId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public Integer getPolicyId() { return policyId; }
    public void setPolicyId(Integer policyId) { this.policyId = policyId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public BigDecimal getCoverageAmount() { return coverageAmount; }
    public void setCoverageAmount(BigDecimal coverageAmount) { this.coverageAmount = coverageAmount; }
    public BigDecimal getPremiumAmount() { return premiumAmount; }
    public void setPremiumAmount(BigDecimal premiumAmount) { this.premiumAmount = premiumAmount; }
    public String getRecommendationReason() { return recommendationReason; }
    public void setRecommendationReason(String recommendationReason) { this.recommendationReason = recommendationReason; }
}
