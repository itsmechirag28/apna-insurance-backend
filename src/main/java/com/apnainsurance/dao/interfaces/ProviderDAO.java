package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.ApprovalStatus;
import java.util.List;
import java.util.Optional;

public interface ProviderDAO extends BaseDAO<Provider, Integer> {
    Optional<Provider> findByUserId(Integer userId);
    boolean existsByRegistrationNo(String registrationNo);
    boolean existsByGstNo(String gstNo);
    List<Provider> findByApprovalStatus(ApprovalStatus approvalStatus);
    boolean updateApprovalStatus(Integer providerId, ApprovalStatus approvalStatus, String rejectionReason);
}
