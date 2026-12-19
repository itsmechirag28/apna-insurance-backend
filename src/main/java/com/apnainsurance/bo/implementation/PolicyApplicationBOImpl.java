package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.bo.interfaces.PolicyApplicationBO;
import com.apnainsurance.dao.interfaces.CustomerDAO;
import com.apnainsurance.dao.interfaces.CustomerPolicyDAO;
import com.apnainsurance.dao.interfaces.PolicyApplicationDAO;
import com.apnainsurance.dao.interfaces.PolicyDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.PolicyApplication;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.ApplicationStatus;
import com.apnainsurance.enums.CustomerPolicyStatus;
import com.apnainsurance.enums.PolicyStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import com.apnainsurance.util.ReferenceGeneratorUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PolicyApplicationBOImpl implements PolicyApplicationBO {

    private final PolicyApplicationDAO policyApplicationDAO;
    private final CustomerDAO customerDAO;
    private final PolicyDAO policyDAO;
    private final CustomerPolicyDAO customerPolicyDAO;
    private final ProviderDAO providerDAO;
    private final NotificationBO notificationBO;
    private final ReferenceGeneratorUtil referenceGeneratorUtil;

    public PolicyApplicationBOImpl(PolicyApplicationDAO policyApplicationDAO,
                                   CustomerDAO customerDAO, PolicyDAO policyDAO,
                                   CustomerPolicyDAO customerPolicyDAO, ProviderDAO providerDAO,
                                   NotificationBO notificationBO,
                                   ReferenceGeneratorUtil referenceGeneratorUtil) {
        this.policyApplicationDAO = policyApplicationDAO;
        this.customerDAO = customerDAO;
        this.policyDAO = policyDAO;
        this.customerPolicyDAO = customerPolicyDAO;
        this.providerDAO = providerDAO;
        this.notificationBO = notificationBO;
        this.referenceGeneratorUtil = referenceGeneratorUtil;
    }

    @Override
    @Transactional
    public PolicyApplication applyForPolicy(Integer customerUserId, Integer policyId, String remarks) {
        Customer customer = customerDAO.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "userId", customerUserId));

        Policy policy = policyDAO.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", "policyId", policyId));

        if (policy.getCategoryId() != 1 || policy.getStatus() != PolicyStatus.ACTIVE) {
            throw new BusinessValidationException("This Life Insurance policy is not currently active for purchase");
        }

        int customerAge = Period.between(customer.getDob(), LocalDate.now()).getYears();
        if (customerAge < policy.getMinAge() || customerAge > policy.getMaxAge()) {
            throw new BusinessValidationException(
                    String.format("Customer age (%d) does not meet policy eligibility (%d - %d years)",
                            customerAge, policy.getMinAge(), policy.getMaxAge())
            );
        }

        if (customerPolicyDAO.existsActivePolicyForCustomer(customer.getCustomerId(), policyId)) {
            throw new BusinessValidationException("You already hold an active policy for: " + policy.getPolicyName());
        }

        PolicyApplication application = new PolicyApplication();
        application.setCustomerId(customer.getCustomerId());
        application.setPolicyId(policyId);
        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setRemarks(remarks);
        PolicyApplication savedApplication = policyApplicationDAO.save(application);

        LocalDate today = LocalDate.now();
        CustomerPolicy pendingPolicy = new CustomerPolicy();
        pendingPolicy.setCustomerId(customer.getCustomerId());
        pendingPolicy.setPolicyId(policyId);
        pendingPolicy.setPolicyNumber(referenceGeneratorUtil.generatePolicyNumber());
        pendingPolicy.setPurchaseDate(today);
        pendingPolicy.setExpiryDate(today.plusMonths(policy.getDurationMonths()));
        pendingPolicy.setPremiumPaid(BigDecimal.ZERO);
        pendingPolicy.setStatus(CustomerPolicyStatus.PENDING_PAYMENT);
        customerPolicyDAO.save(pendingPolicy);

        Provider provider = providerDAO.findById(policy.getProviderId()).orElse(null);
        if (provider != null) {
            notificationBO.sendNotification(
                    provider.getUserId(),
                    "New Life Insurance Application",
                    "Customer " + customer.getFirstName() + " " + customer.getLastName()
                            + " applied for policy '" + policy.getPolicyName() + "'."
            );
        }

        return savedApplication;
    }

    @Override
    public PolicyApplication getApplicationById(Integer applicationId) {
        return policyApplicationDAO.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("PolicyApplication", "applicationId", applicationId));
    }

    @Override
    public List<PolicyApplication> getApplicationsByCustomerId(Integer customerId) {
        return policyApplicationDAO.findByCustomerId(customerId);
    }

    @Override
    public List<PolicyApplication> getApplicationsByProviderId(Integer providerId) {
        return policyApplicationDAO.findByProviderId(providerId);
    }

    @Override
    @Transactional
    public PolicyApplication updateApplicationStatus(Integer applicationId, Integer providerUserId,
                                                     ApplicationStatus status, String remarks) {
        Provider provider = providerDAO.findByUserId(providerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "userId", providerUserId));

        PolicyApplication application = getApplicationById(applicationId);
        if (application.getPolicy() == null
                || !application.getPolicy().getProviderId().equals(provider.getProviderId())) {
            throw new UnauthorizedActionException("You are not authorized to review applications for another provider");
        }

        policyApplicationDAO.updateStatus(applicationId, status, remarks);
        return getApplicationById(applicationId);
    }
}
