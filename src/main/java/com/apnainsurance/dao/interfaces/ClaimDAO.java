package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.Claim;
import com.apnainsurance.entity.view.ClaimTrackingView;
import com.apnainsurance.enums.ClaimStatus;
import com.apnainsurance.enums.PaymentStatus;
import java.util.List;

public interface ClaimDAO extends BaseDAO<Claim, Integer> {
    List<Claim> findByCustomerPolicyId(Integer customerPolicyId);
    List<Claim> findByCustomerId(Integer customerId);
    List<Claim> findByProviderId(Integer providerId);
    List<ClaimTrackingView> findClaimTrackingByCustomerId(Integer customerId);
    boolean updateClaimStatus(Integer claimId, ClaimStatus status, String providerRemarks, PaymentStatus paymentStatus);
}
