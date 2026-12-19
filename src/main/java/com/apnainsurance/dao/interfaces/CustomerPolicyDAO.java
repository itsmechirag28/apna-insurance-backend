package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.enums.CustomerPolicyStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CustomerPolicyDAO extends BaseDAO<CustomerPolicy, Integer> {
    Optional<CustomerPolicy> findByPolicyNumber(String policyNumber);
    List<CustomerPolicy> findByCustomerId(Integer customerId);
    List<CustomerPolicy> findByProviderId(Integer providerId);
    boolean existsActivePolicyForCustomer(Integer customerId, Integer policyId);
    boolean updateStatus(Integer customerPolicyId, CustomerPolicyStatus status);
    boolean updateExpiryAndStatus(Integer customerPolicyId, LocalDate newExpiryDate, BigDecimal additionalPremiumPaid, CustomerPolicyStatus status);
}
