package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.bo.interfaces.RenewalBO;
import com.apnainsurance.dao.interfaces.CustomerDAO;
import com.apnainsurance.dao.interfaces.CustomerPolicyDAO;
import com.apnainsurance.dao.interfaces.PaymentDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.dao.interfaces.RenewalDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Payment;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.Renewal;
import com.apnainsurance.entity.view.DueRenewalView;
import com.apnainsurance.enums.CustomerPolicyStatus;
import com.apnainsurance.enums.PaymentStatus;
import com.apnainsurance.enums.PaymentType;
import com.apnainsurance.enums.RenewalStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import com.apnainsurance.util.ReferenceGeneratorUtil;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RenewalBOImpl implements RenewalBO {

    private final RenewalDAO renewalDAO;
    private final CustomerPolicyDAO customerPolicyDAO;
    private final CustomerDAO customerDAO;
    private final ProviderDAO providerDAO;
    private final PaymentDAO paymentDAO;
    private final NotificationBO notificationBO;
    private final ReferenceGeneratorUtil referenceGeneratorUtil;

    public RenewalBOImpl(RenewalDAO renewalDAO, CustomerPolicyDAO customerPolicyDAO,
                         CustomerDAO customerDAO, ProviderDAO providerDAO,
                         PaymentDAO paymentDAO, NotificationBO notificationBO,
                         ReferenceGeneratorUtil referenceGeneratorUtil) {
        this.renewalDAO = renewalDAO;
        this.customerPolicyDAO = customerPolicyDAO;
        this.customerDAO = customerDAO;
        this.providerDAO = providerDAO;
        this.paymentDAO = paymentDAO;
        this.notificationBO = notificationBO;
        this.referenceGeneratorUtil = referenceGeneratorUtil;
    }

    @Override
    @Transactional
    public Renewal requestPolicyRenewal(Integer customerUserId, Integer customerPolicyId, String remarks) {
        Customer customer = customerDAO.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "userId", customerUserId));

        CustomerPolicy cp = customerPolicyDAO.findById(customerPolicyId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomerPolicy", "customerPolicyId", customerPolicyId));

        if (!cp.getCustomerId().equals(customer.getCustomerId())) {
            throw new UnauthorizedActionException("You cannot request renewal for another customer's policy");
        }

        if (cp.getStatus() != CustomerPolicyStatus.ACTIVE && cp.getStatus() != CustomerPolicyStatus.EXPIRED) {
            throw new BusinessValidationException("Only ACTIVE or EXPIRED policies are eligible for renewal");
        }

        if (renewalDAO.hasPendingRenewal(customerPolicyId)) {
            throw new BusinessValidationException("A pending renewal request already exists for this policy");
        }

        Renewal renewal = new Renewal();
        renewal.setCustomerPolicyId(customerPolicyId);
        renewal.setRenewalPremium(cp.getPolicy().getPremiumAmount());
        renewal.setRenewalDate(LocalDate.now());
        renewal.setStatus(RenewalStatus.PENDING);
        renewal.setRemarks(remarks);

        Renewal savedRenewal = renewalDAO.save(renewal);

        if (cp.getPolicy() != null && cp.getPolicy().getProvider() != null) {
            notificationBO.sendNotification(
                    cp.getPolicy().getProvider().getUserId(),
                    "New Policy Renewal Request",
                    "Customer " + customer.getFirstName() + " " + customer.getLastName()
                            + " requested renewal for policy " + cp.getPolicyNumber() + "."
            );
        }

        return savedRenewal;
    }

    @Override
    @Transactional
    public Renewal decideRenewalRequest(Integer renewalId, Integer providerUserId,
                                        RenewalStatus decision, String remarks) {
        if (decision != RenewalStatus.APPROVED && decision != RenewalStatus.REJECTED) {
            throw new BusinessValidationException("Renewal decision must be APPROVED or REJECTED");
        }

        Provider provider = providerDAO.findByUserId(providerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "userId", providerUserId));

        Renewal renewal = renewalDAO.findById(renewalId)
                .orElseThrow(() -> new ResourceNotFoundException("Renewal", "renewalId", renewalId));

        if (renewal.getStatus() != RenewalStatus.PENDING) {
            throw new BusinessValidationException("Renewal request has already been processed (" + renewal.getStatus() + ")");
        }

        CustomerPolicy cp = customerPolicyDAO.findById(renewal.getCustomerPolicyId())
                .orElseThrow(() -> new ResourceNotFoundException("CustomerPolicy", "customerPolicyId", renewal.getCustomerPolicyId()));

        if (cp.getPolicy() == null || !cp.getPolicy().getProviderId().equals(provider.getProviderId())) {
            throw new UnauthorizedActionException("You are not authorized to process renewals for another provider");
        }

        if (decision == RenewalStatus.REJECTED && (remarks == null || remarks.isBlank())) {
            throw new BusinessValidationException("Rejection remarks are required when rejecting a renewal request");
        }

        renewalDAO.updateRenewalStatus(renewalId, decision, remarks);

        if (decision == RenewalStatus.APPROVED) {
            LocalDate baseDate = cp.getExpiryDate().isAfter(LocalDate.now())
                    ? cp.getExpiryDate() : LocalDate.now();
            int extensionMonths = cp.getPolicy().getDurationMonths();
            LocalDate newExpiryDate = baseDate.plusMonths(extensionMonths);

            customerPolicyDAO.updateExpiryAndStatus(
                    cp.getCustomerPolicyId(),
                    newExpiryDate,
                    renewal.getRenewalPremium(),
                    CustomerPolicyStatus.ACTIVE
            );

            Payment renewalPayment = new Payment();
            renewalPayment.setCustomerId(cp.getCustomerId());
            renewalPayment.setCustomerPolicyId(cp.getCustomerPolicyId());
            renewalPayment.setAmount(renewal.getRenewalPremium());
            renewalPayment.setPaymentType(PaymentType.RENEWAL);
            renewalPayment.setPaymentStatus(PaymentStatus.SUCCESS);
            renewalPayment.setTransactionReference(referenceGeneratorUtil.generateTransactionReference());
            paymentDAO.save(renewalPayment);

            notificationBO.sendNotification(
                    cp.getCustomer().getUserId(),
                    "Policy Renewal Approved",
                    "Your renewal for policy " + cp.getPolicyNumber()
                            + " has been APPROVED. New expiry date: " + newExpiryDate + "."
            );
        } else {
            notificationBO.sendNotification(
                    cp.getCustomer().getUserId(),
                    "Policy Renewal Rejected",
                    "Your renewal request for policy " + cp.getPolicyNumber()
                            + " was REJECTED. Remarks: " + remarks.trim()
            );
        }

        return renewalDAO.findById(renewalId).orElse(renewal);
    }

    @Override
    public List<Renewal> getRenewalsByCustomerId(Integer customerId) {
        return renewalDAO.findByCustomerId(customerId);
    }

    @Override
    public List<Renewal> getRenewalsByProviderId(Integer providerId) {
        return renewalDAO.findByProviderId(providerId);
    }

    @Override
    public List<DueRenewalView> getDueRenewalsForCustomer(Integer customerId) {
        return renewalDAO.findDueRenewalsByCustomerId(customerId);
    }
}
