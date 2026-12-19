package com.apnainsurance.entity;

import java.util.Objects;

public class Recommendation {

    private Integer recommendationId;
    private Integer customerId;
    private Integer policyId;
    private String recommendationReason;
    private Customer customer;
    private Policy policy;

    public Recommendation() {
    }

    public Recommendation(Integer recommendationId, Integer customerId,
                          Integer policyId, String recommendationReason) {
        this.recommendationId = recommendationId;
        this.customerId = customerId;
        this.policyId = policyId;
        this.recommendationReason = recommendationReason;
    }

    public Integer getRecommendationId() { return recommendationId; }
    public void setRecommendationId(Integer recommendationId) { this.recommendationId = recommendationId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public Integer getPolicyId() { return policyId; }
    public void setPolicyId(Integer policyId) { this.policyId = policyId; }
    public String getRecommendationReason() { return recommendationReason; }
    public void setRecommendationReason(String recommendationReason) { this.recommendationReason = recommendationReason; }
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
        if (!(o instanceof Recommendation that)) return false;
        return Objects.equals(recommendationId, that.recommendationId);
    }

    @Override
    public int hashCode() { return Objects.hash(recommendationId); }
}
