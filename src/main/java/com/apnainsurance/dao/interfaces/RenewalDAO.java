package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.Renewal;
import com.apnainsurance.entity.view.DueRenewalView;
import com.apnainsurance.enums.RenewalStatus;
import java.util.List;

public interface RenewalDAO extends BaseDAO<Renewal, Integer> {
    List<Renewal> findByCustomerPolicyId(Integer customerPolicyId);
    List<Renewal> findByCustomerId(Integer customerId);
    List<Renewal> findByProviderId(Integer providerId);
    List<DueRenewalView> findDueRenewalsByCustomerId(Integer customerId);
    boolean hasPendingRenewal(Integer customerPolicyId);
    boolean updateRenewalStatus(Integer renewalId, RenewalStatus status, String remarks);
}
