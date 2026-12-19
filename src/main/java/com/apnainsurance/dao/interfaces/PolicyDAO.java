package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.Policy;
import com.apnainsurance.enums.PolicyStatus;
import java.math.BigDecimal;
import java.util.List;

public interface PolicyDAO extends BaseDAO<Policy, Integer> {
    boolean existsByProductCode(String productCode);
    List<Policy> findByProviderId(Integer providerId);
    List<Policy> findByStatus(PolicyStatus status);
    List<Policy> findActivePoliciesByIds(List<Integer> policyIds);
    List<Policy> searchActivePolicies(String keyword, BigDecimal maxPremium, BigDecimal minCoverage, Integer customerAge);
    boolean updateStatus(Integer policyId, PolicyStatus status);
}
