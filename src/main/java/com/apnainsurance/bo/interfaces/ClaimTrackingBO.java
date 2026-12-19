package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.Claim;
import com.apnainsurance.entity.ClaimStatusHistory;
import com.apnainsurance.entity.view.ClaimTrackingView;
import com.apnainsurance.enums.ClaimStatus;
import java.util.List;
public interface ClaimTrackingBO {
    Claim updateClaimMilestone(Integer claimId, Integer providerUserId, ClaimStatus newStatus, String comments);
    Claim getClaimWithFullTracking(Integer claimId);
    List<ClaimStatusHistory> getClaimHistory(Integer claimId);
    List<ClaimTrackingView> getCustomerClaimTrackingSummary(Integer customerId);
}
