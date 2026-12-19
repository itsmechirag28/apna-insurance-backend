package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.Renewal;
import com.apnainsurance.entity.view.DueRenewalView;
import com.apnainsurance.enums.RenewalStatus;
import java.util.List;
public interface RenewalBO {
    Renewal requestPolicyRenewal(Integer customerUserId, Integer customerPolicyId, String remarks);
    Renewal decideRenewalRequest(Integer renewalId, Integer providerUserId, RenewalStatus decision, String remarks);
    List<Renewal> getRenewalsByCustomerId(Integer customerId);
    List<Renewal> getRenewalsByProviderId(Integer providerId);
    List<DueRenewalView> getDueRenewalsForCustomer(Integer customerId);
}
