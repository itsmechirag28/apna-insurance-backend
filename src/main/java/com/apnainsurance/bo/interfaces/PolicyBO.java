package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.enums.PolicyStatus;
import java.math.BigDecimal;
import java.util.List;
public interface PolicyBO {
    Policy createLifeInsurancePolicy(Integer providerUserId, Policy policy);
    Policy updateLifeInsurancePolicy(Integer policyId, Integer providerUserId, Policy updatedPolicy);
    Policy getPolicyById(Integer policyId);
    List<Policy> getAllPolicies();
    List<Policy> getPoliciesByProviderId(Integer providerId);
    List<Policy> getActiveLifeInsurancePolicies();
    List<Policy> searchActivePolicies(String keyword, BigDecimal maxPremium, BigDecimal minCoverage, Integer customerAge);
    Policy reviewPolicyByAdmin(Integer policyId, Integer adminUserId, PolicyStatus decision, String remarks);
}
