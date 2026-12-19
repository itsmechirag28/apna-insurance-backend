package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.PolicyApplication;
import com.apnainsurance.enums.ApplicationStatus;
import java.util.List;

public interface PolicyApplicationDAO extends BaseDAO<PolicyApplication, Integer> {
    List<PolicyApplication> findByCustomerId(Integer customerId);
    List<PolicyApplication> findByPolicyId(Integer policyId);
    List<PolicyApplication> findByProviderId(Integer providerId);
    boolean updateStatus(Integer applicationId, ApplicationStatus status, String remarks);
}
