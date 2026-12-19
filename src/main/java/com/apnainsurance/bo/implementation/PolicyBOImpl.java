package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.bo.interfaces.PolicyBO;
import com.apnainsurance.dao.interfaces.AdminActivityDAO;
import com.apnainsurance.dao.interfaces.PolicyDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.AdminActivity;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.ApprovalStatus;
import com.apnainsurance.enums.PolicyStatus;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.DuplicateResourceException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PolicyBOImpl implements PolicyBO {

    private static final int LIFE_INSURANCE_CATEGORY_ID = 1;

    private final PolicyDAO policyDAO;
    private final ProviderDAO providerDAO;
    private final AdminActivityDAO adminActivityDAO;
    private final UserDAO userDAO;
    private final NotificationBO notificationBO;

    public PolicyBOImpl(PolicyDAO policyDAO, ProviderDAO providerDAO,
                        AdminActivityDAO adminActivityDAO, UserDAO userDAO,
                        NotificationBO notificationBO) {
        this.policyDAO = policyDAO;
        this.providerDAO = providerDAO;
        this.adminActivityDAO = adminActivityDAO;
        this.userDAO = userDAO;
        this.notificationBO = notificationBO;
    }

    @Override
    @Transactional
    public Policy createLifeInsurancePolicy(Integer providerUserId, Policy policy) {
        Provider provider = providerDAO.findByUserId(providerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "userId", providerUserId));

        if (provider.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new UnauthorizedActionException("Only Admin-approved insurance providers can create Life Insurance policies");
        }

        validateLifeInsurancePolicy(policy);

        String cleanCode = policy.getProductCode().trim().toUpperCase();
        if (policyDAO.existsByProductCode(cleanCode)) {
            throw new DuplicateResourceException("Policy product code already exists: " + cleanCode);
        }

        policy.setProviderId(provider.getProviderId());
        policy.setCategoryId(LIFE_INSURANCE_CATEGORY_ID);
        policy.setProductCode(cleanCode);
        policy.setStatus(PolicyStatus.PENDING_APPROVAL);

        Policy savedPolicy = policyDAO.save(policy);

        notificationBO.notifyAllAdmins(
                "New Life Insurance Policy Submitted",
                "Provider '" + provider.getCompanyName() + "' submitted policy '"
                        + savedPolicy.getPolicyName() + "' (" + savedPolicy.getProductCode() + ") for approval."
        );

        return savedPolicy;
    }

    @Override
    @Transactional
    public Policy updateLifeInsurancePolicy(Integer policyId, Integer providerUserId, Policy updatedPolicy) {
        Provider provider = providerDAO.findByUserId(providerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "userId", providerUserId));

        if (provider.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new UnauthorizedActionException("Only Admin-approved insurance providers can update policies");
        }

        Policy existing = getPolicyById(policyId);
        if (!existing.getProviderId().equals(provider.getProviderId())) {
            throw new UnauthorizedActionException("You can only update policies owned by your company");
        }

        updatedPolicy.setProductCode(existing.getProductCode());
        validateLifeInsurancePolicy(updatedPolicy);

        updatedPolicy.setPolicyId(policyId);
        updatedPolicy.setProviderId(provider.getProviderId());
        updatedPolicy.setCategoryId(LIFE_INSURANCE_CATEGORY_ID);

        policyDAO.update(updatedPolicy);
        return getPolicyById(policyId);
    }

    @Override
    public Policy getPolicyById(Integer policyId) {
        return policyDAO.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Life Insurance Policy", "policyId", policyId));
    }

    @Override
    public List<Policy> getAllPolicies() {
        return policyDAO.findAll();
    }

    @Override
    public List<Policy> getPoliciesByProviderId(Integer providerId) {
        return policyDAO.findByProviderId(providerId);
    }

    @Override
    public List<Policy> getActiveLifeInsurancePolicies() {
        return policyDAO.findByStatus(PolicyStatus.ACTIVE);
    }

    @Override
    public List<Policy> searchActivePolicies(String keyword, BigDecimal maxPremium,
                                             BigDecimal minCoverage, Integer customerAge) {
        if (maxPremium != null && maxPremium.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException("Maximum premium filter must be greater than zero");
        }
        if (minCoverage != null && minCoverage.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException("Minimum coverage filter must be greater than zero");
        }
        if (customerAge != null && (customerAge < 18 || customerAge > 100)) {
            throw new BusinessValidationException("Customer age filter must be between 18 and 100");
        }
        return policyDAO.searchActivePolicies(keyword, maxPremium, minCoverage, customerAge);
    }

    @Override
    @Transactional
    public Policy reviewPolicyByAdmin(Integer policyId, Integer adminUserId,
                                      PolicyStatus decision, String remarks) {
        User admin = userDAO.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin User", "userId", adminUserId));
        if (admin.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedActionException("Only Admin users can approve or reject policies");
        }
        if (decision != PolicyStatus.ACTIVE && decision != PolicyStatus.REJECTED && decision != PolicyStatus.INACTIVE) {
            throw new BusinessValidationException("Policy status decision must be ACTIVE, REJECTED, or INACTIVE");
        }

        Policy policy = getPolicyById(policyId);
        policyDAO.updateStatus(policyId, decision);

        AdminActivity activity = new AdminActivity();
        activity.setAdminUserId(adminUserId);
        activity.setActivityDescription("Policy '" + policy.getPolicyName() + "' ("
                + policy.getProductCode() + ") status updated to " + decision.name());
        adminActivityDAO.save(activity);

        Provider provider = providerDAO.findById(policy.getProviderId()).orElse(null);
        if (provider != null) {
            String note = (remarks != null && !remarks.isBlank()) ? " Remarks: " + remarks.trim() : "";
            notificationBO.sendNotification(
                    provider.getUserId(),
                    "Policy Status Updated: " + decision.name(),
                    "Your Life Insurance policy '" + policy.getPolicyName() + "' ("
                            + policy.getProductCode() + ") is now " + decision.name() + "." + note
            );
        }

        return getPolicyById(policyId);
    }

    private void validateLifeInsurancePolicy(Policy policy) {
        if (policy == null) {
            throw new BusinessValidationException("Policy details are required");
        }
        if (policy.getCategoryId() != null && policy.getCategoryId() != LIFE_INSURANCE_CATEGORY_ID) {
            throw new BusinessValidationException("Only Life Insurance policies (categoryId = 1) are supported");
        }
        if (policy.getProductCode() == null || policy.getProductCode().isBlank()
                || policy.getPolicyName() == null || policy.getPolicyName().isBlank()) {
            throw new BusinessValidationException("Product code and policy name are required");
        }
        if (policy.getCoverageAmount() == null || policy.getCoverageAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException("Coverage amount must be greater than zero");
        }
        if (policy.getMinSumInsured() == null || policy.getMaxSumInsured() == null
                || policy.getMinSumInsured().compareTo(BigDecimal.ZERO) <= 0
                || policy.getMaxSumInsured().compareTo(policy.getMinSumInsured()) < 0) {
            throw new BusinessValidationException("Invalid min/max sum insured range");
        }
        if (policy.getPremiumAmount() == null || policy.getPremiumAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException("Premium amount must be greater than zero");
        }
        if (policy.getPremiumPaymentFrequency() == null) {
            throw new BusinessValidationException("Premium payment frequency is required");
        }
        if (policy.getDurationMonths() == null || policy.getDurationMonths() <= 0) {
            throw new BusinessValidationException("Policy duration in months must be greater than zero");
        }
        if (policy.getMinAge() == null || policy.getMaxAge() == null
                || policy.getMinAge() < 18 || policy.getMaxAge() < policy.getMinAge()) {
            throw new BusinessValidationException("Eligibility age range must have minAge >= 18 and maxAge >= minAge");
        }
    }
}
