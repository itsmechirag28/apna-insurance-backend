package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.ClaimTrackingBO;
import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.dao.interfaces.ClaimDAO;
import com.apnainsurance.dao.interfaces.ClaimStatusHistoryDAO;
import com.apnainsurance.dao.interfaces.DocumentDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.entity.Claim;
import com.apnainsurance.entity.ClaimStatusHistory;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.view.ClaimTrackingView;
import com.apnainsurance.enums.ClaimStatus;
import com.apnainsurance.enums.PaymentStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimTrackingBOImpl implements ClaimTrackingBO {

    private final ClaimDAO claimDAO;
    private final ClaimStatusHistoryDAO claimStatusHistoryDAO;
    private final DocumentDAO documentDAO;
    private final ProviderDAO providerDAO;
    private final NotificationBO notificationBO;

    public ClaimTrackingBOImpl(ClaimDAO claimDAO, ClaimStatusHistoryDAO claimStatusHistoryDAO,
                               DocumentDAO documentDAO, ProviderDAO providerDAO,
                               NotificationBO notificationBO) {
        this.claimDAO = claimDAO;
        this.claimStatusHistoryDAO = claimStatusHistoryDAO;
        this.documentDAO = documentDAO;
        this.providerDAO = providerDAO;
        this.notificationBO = notificationBO;
    }

    @Override
    @Transactional
    public Claim updateClaimMilestone(Integer claimId, Integer providerUserId,
                                      ClaimStatus newStatus, String comments) {
        if (newStatus == null) {
            throw new BusinessValidationException("Target claim status is required");
        }

        Provider provider = providerDAO.findByUserId(providerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "userId", providerUserId));

        Claim claim = claimDAO.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", "claimId", claimId));

        if (claim.getCustomerPolicy() == null
                || claim.getCustomerPolicy().getPolicy() == null
                || !claim.getCustomerPolicy().getPolicy().getProviderId().equals(provider.getProviderId())) {
            throw new UnauthorizedActionException("You are not authorized to process claims belonging to another provider");
        }

        validateStatusTransition(claim.getStatus(), newStatus);

        if (newStatus == ClaimStatus.REJECTED && (comments == null || comments.isBlank())) {
            throw new BusinessValidationException("Comments explaining the rejection reason are required");
        }

        PaymentStatus updatedPaymentStatus = claim.getPaymentStatus();
        if (newStatus == ClaimStatus.APPROVED) {
            updatedPaymentStatus = PaymentStatus.SUCCESS;
        } else if (newStatus == ClaimStatus.REJECTED) {
            updatedPaymentStatus = PaymentStatus.FAILED;
        }

        String cleanComments = (comments != null && !comments.isBlank())
                ? comments.trim() : "Status updated to " + newStatus.name();

        claimDAO.updateClaimStatus(claimId, newStatus, cleanComments, updatedPaymentStatus);

        ClaimStatusHistory historyEntry = new ClaimStatusHistory();
        historyEntry.setClaimId(claimId);
        historyEntry.setStatus(newStatus);
        historyEntry.setComments(cleanComments);
        claimStatusHistoryDAO.save(historyEntry);

        if (claim.getCustomerPolicy().getCustomer() != null) {
            Integer customerUserId = claim.getCustomerPolicy().getCustomer().getUserId();
            notificationBO.sendNotification(
                    customerUserId,
                    "Claim #" + claimId + " Status: " + newStatus.name(),
                    "Your claim for policy " + claim.getCustomerPolicy().getPolicyNumber()
                            + " moved to " + newStatus.name() + ". Remarks: " + cleanComments
            );
        }

        return getClaimWithFullTracking(claimId);
    }

    @Override
    public Claim getClaimWithFullTracking(Integer claimId) {
        Claim claim = claimDAO.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", "claimId", claimId));
        claim.setStatusHistory(claimStatusHistoryDAO.findByClaimId(claimId));
        claim.setClaimDocuments(documentDAO.findMetadataByClaimId(claimId));
        return claim;
    }

    @Override
    public List<ClaimStatusHistory> getClaimHistory(Integer claimId) {
        claimDAO.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", "claimId", claimId));
        return claimStatusHistoryDAO.findByClaimId(claimId);
    }

    @Override
    public List<ClaimTrackingView> getCustomerClaimTrackingSummary(Integer customerId) {
        return claimDAO.findClaimTrackingByCustomerId(customerId);
    }

    private void validateStatusTransition(ClaimStatus current, ClaimStatus target) {
        if (current == target) {
            throw new BusinessValidationException("Claim is already in status: " + current);
        }
        if (current == ClaimStatus.APPROVED || current == ClaimStatus.REJECTED) {
            throw new BusinessValidationException("Cannot change status of a finalized claim (" + current + ")");
        }
        if (current == ClaimStatus.CLAIM_SUBMITTED
                && target != ClaimStatus.UNDER_REVIEW
                && target != ClaimStatus.REJECTED) {
            throw new BusinessValidationException(
                    "Submitted claims must move to UNDER_REVIEW before being APPROVED"
            );
        }
        if (current == ClaimStatus.UNDER_REVIEW
                && target != ClaimStatus.APPROVED
                && target != ClaimStatus.REJECTED) {
            throw new BusinessValidationException("Claims under review can only move to APPROVED or REJECTED");
        }
    }
}
