package com.apnainsurance.dto.response;

import java.util.ArrayList;
import java.util.List;

public class PolicyComparisonResponseDTO {

    private int comparedCount;
    private String categoryName;
    private Integer lowestPremiumPolicyId;
    private Integer highestCoveragePolicyId;
    private List<PolicyResponseDTO> policies = new ArrayList<>();

    public PolicyComparisonResponseDTO() {
        this.categoryName = "Life Insurance";
    }

    public int getComparedCount() { return comparedCount; }
    public void setComparedCount(int comparedCount) { this.comparedCount = comparedCount; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Integer getLowestPremiumPolicyId() { return lowestPremiumPolicyId; }
    public void setLowestPremiumPolicyId(Integer lowestPremiumPolicyId) { this.lowestPremiumPolicyId = lowestPremiumPolicyId; }
    public Integer getHighestCoveragePolicyId() { return highestCoveragePolicyId; }
    public void setHighestCoveragePolicyId(Integer highestCoveragePolicyId) { this.highestCoveragePolicyId = highestCoveragePolicyId; }
    public List<PolicyResponseDTO> getPolicies() { return policies; }
    public void setPolicies(List<PolicyResponseDTO> policies) {
        this.policies = policies != null ? policies : new ArrayList<>();
        this.comparedCount = this.policies.size();
    }
}
