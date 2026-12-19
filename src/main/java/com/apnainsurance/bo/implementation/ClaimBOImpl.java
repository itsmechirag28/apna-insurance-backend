package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.ClaimBO;
import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.dao.interfaces.ClaimDAO;
import com.apnainsurance.dao.interfaces.ClaimStatusHistoryDAO;
import com.apnainsurance.dao.interfaces.CustomerDAO;
import com.apnainsurance.dao.interfaces.CustomerPolicyDAO;
import com.apnainsurance.entity.Claim;
import com.apnainsurance.entity.ClaimStatusHistory;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.enums.ClaimStatus;
import com.apnainsurance.enums.CustomerPolicyStatus;
import com.apnainsurance.enums.PaymentStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimBOImpl implements ClaimBO {

    private final ClaimDAO claimDAO;
    private final ClaimStatusHistoryDAO claimStatusHistoryDAO;
    private final CustomerPolicyDAO customerPolicyDAO;
    private final CustomerDAO customerDAO;
    private final NotificationBO notificationBO;

    public ClaimBOImpl(ClaimDAO claimDAO, ClaimStatusHistoryDAO claimStatusHistoryDAO,
                       CustomerPolicyDAO customerPolicyDAO, CustomerDAO customerDAO,
                       NotificationBO notificationBO) {
        this.claimDAO = claimDAO;
        this.claimStatusHistoryDAO = claimStatusHistoryDAO;
        this.customerPolicyDAO = customerPolicyDAO;
        this.customerDAO = customerDAO;
        this.notificationBO = notificationBO;
    }

    @Override
    @Transactional
    public Claim submitClaim(Integer customerUserId, Integer customerPolicyId, String claimType,
                             LocalDate incidentDate, BigDecimal claimAmount, String description) {
        if (claimType == null || claimType.isBlank()) {
            throw new BusinessValidationException("Claim type is required");
        }
        if (incidentDate == null || incidentDate.isAfter(LocalDate.now())) {
            throw new BusinessValidationException("Incident date cannot be null or in the future");
        }
        if (claimAmount == null || claimAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException("Claim amount must be greater than zero");
        }

        Customer customer = customerDAO.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "userId", customerUserId));

        CustomerPolicy customerPolicy = customerPolicyDAO.findById(customerPolicyId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomerPolicy", "customerPolicyId", customerPolicyId));

        if (!customerPolicy.getCustomerId().equals(customer.getCustomerId())) {
            throw new UnauthorizedActionException("You can only file claims against your own purchased policies");
        }

        if (customerPolicy.getStatus() != CustomerPolicyStatus.ACTIVE) {
            throw new BusinessValidationException("Claims can only be submitted against ACTIVE policies");
        }

        if (incidentDate.isBefore(customerPolicy.getPurchaseDate())
                || incidentDate.isAfter(customerPolicy.getExpiryDate())) {
            throw new BusinessValidationException("Incident date must fall within the policy coverage period ("
                    + customerPolicy.getPurchaseDate() + " to " + customerPolicy.getExpiryDate() + ")");
        }

        if (customerPolicy.getPolicy() != null
                && claimAmount.compareTo(customerPolicy.getPolicy().getCoverageAmount()) > 0) {
            throw new BusinessValidationException("Claim amount (" + claimAmount
                    + ") exceeds maximum policy coverage (" + customerPolicy.getPolicy().getCoverageAmount() + ")");
        }

        Claim claim = new Claim();
        claim.setCustomerPolicyId(customerPolicyId);
        claim.setClaimType(claimType.trim());
        claim.setIncidentDate(incidentDate);
        claim.setClaimAmount(claimAmount);
        claim.setDescription(description);
        claim.setStatus(ClaimStatus.CLAIM_SUBMITTED);
        claim.setPaymentStatus(PaymentStatus.PENDING);
        Claim savedClaim = claimDAO.save(claim);

        ClaimStatusHistory initialHistory = new ClaimStatusHistory();
        initialHistory.setClaimId(savedClaim.getClaimId());
        initialHistory.setStatus(ClaimStatus.CLAIM_SUBMITTED);
        initialHistory.setComments("Claim submitted by customer for policy " + customerPolicy.getPolicyNumber());
        ClaimStatusHistory savedHistory = claimStatusHistoryDAO.save(initialHistory);
        savedClaim.setStatusHistory(List.of(savedHistory));

        if (customerPolicy.getPolicy() != null && customerPolicy.getPolicy().getProvider() != null) {
            Integer providerUserId = customerPolicy.getPolicy().getProvider().getUserId();
            notificationBO.sendNotification(
                    providerUserId,
                    "New Life Insurance Claim Submitted",
                    "Claim #" + savedClaim.getClaimId() + " for INR " + claimAmount
                            + " submitted under policy " + customerPolicy.getPolicyNumber() + "."
            );
        }

        return savedClaim;
    }

    @Override
    public Claim getClaimById(Integer claimId) {
        return claimDAO.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", "claimId", claimId));
    }

    @Override
    public List<Claim> getClaimsByCustomerId(Integer customerId) {
        return claimDAO.findByCustomerId(customerId);
    }

    @Override
    public List<Claim> getClaimsByProviderId(Integer providerId) {
        return claimDAO.findByProviderId(providerId);
    }

    @Override
    public List<Claim> getAllClaims() {
        return claimDAO.findAll();
    }
}
