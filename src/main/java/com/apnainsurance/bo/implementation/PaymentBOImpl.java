package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.bo.interfaces.PaymentBO;
import com.apnainsurance.dao.interfaces.CustomerDAO;
import com.apnainsurance.dao.interfaces.CustomerPolicyDAO;
import com.apnainsurance.dao.interfaces.PaymentDAO;
import com.apnainsurance.dao.interfaces.PolicyApplicationDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Payment;
import com.apnainsurance.entity.PolicyApplication;
import com.apnainsurance.enums.ApplicationStatus;
import com.apnainsurance.enums.CustomerPolicyStatus;
import com.apnainsurance.enums.PaymentStatus;
import com.apnainsurance.enums.PaymentType;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import com.apnainsurance.util.ReferenceGeneratorUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentBOImpl implements PaymentBO {

    private final PaymentDAO paymentDAO;
    private final CustomerPolicyDAO customerPolicyDAO;
    private final PolicyApplicationDAO policyApplicationDAO;
    private final CustomerDAO customerDAO;
    private final NotificationBO notificationBO;
    private final ReferenceGeneratorUtil referenceGeneratorUtil;

    public PaymentBOImpl(PaymentDAO paymentDAO, CustomerPolicyDAO customerPolicyDAO,
                         PolicyApplicationDAO policyApplicationDAO, CustomerDAO customerDAO,
                         NotificationBO notificationBO, ReferenceGeneratorUtil referenceGeneratorUtil) {
        this.paymentDAO = paymentDAO;
        this.customerPolicyDAO = customerPolicyDAO;
        this.policyApplicationDAO = policyApplicationDAO;
        this.customerDAO = customerDAO;
        this.notificationBO = notificationBO;
        this.referenceGeneratorUtil = referenceGeneratorUtil;
    }

    @Override
    @Transactional
    public Payment processPolicyPayment(Integer customerUserId, Integer customerPolicyId,
                                        BigDecimal amount, PaymentType paymentType, boolean simulateSuccess) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException("Payment amount must be greater than zero");
        }
        if (paymentType == null) {
            throw new BusinessValidationException("Payment type is required");
        }

        Customer customer = customerDAO.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "userId", customerUserId));

        CustomerPolicy customerPolicy = customerPolicyDAO.findById(customerPolicyId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomerPolicy", "customerPolicyId", customerPolicyId));

        if (!customerPolicy.getCustomerId().equals(customer.getCustomerId())) {
            throw new UnauthorizedActionException("You cannot make a payment for another customer's policy");
        }

        if (customerPolicy.getPolicy() != null
                && amount.compareTo(customerPolicy.getPolicy().getPremiumAmount()) < 0) {
            throw new BusinessValidationException("Payment amount cannot be less than the policy premium: "
                    + customerPolicy.getPolicy().getPremiumAmount());
        }

        PaymentStatus finalPaymentStatus = simulateSuccess ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;

        Payment payment = new Payment();
        payment.setCustomerId(customer.getCustomerId());
        payment.setCustomerPolicyId(customerPolicyId);
        payment.setAmount(amount);
        payment.setPaymentType(paymentType);
        payment.setPaymentStatus(finalPaymentStatus);
        payment.setTransactionReference(referenceGeneratorUtil.generateTransactionReference());
        Payment savedPayment = paymentDAO.save(payment);

        if (simulateSuccess) {
            LocalDate today = LocalDate.now();
            int durationMonths = customerPolicy.getPolicy() != null
                    ? customerPolicy.getPolicy().getDurationMonths() : 12;

            customerPolicy.setPurchaseDate(today);
            customerPolicy.setExpiryDate(today.plusMonths(durationMonths));
            customerPolicy.setPremiumPaid(customerPolicy.getPremiumPaid().add(amount));
            customerPolicy.setStatus(CustomerPolicyStatus.ACTIVE);
            customerPolicyDAO.update(customerPolicy);

            List<PolicyApplication> apps = policyApplicationDAO.findByCustomerId(customer.getCustomerId());
            for (PolicyApplication app : apps) {
                if (app.getPolicyId().equals(customerPolicy.getPolicyId())
                        && app.getStatus() != ApplicationStatus.COMPLETED) {
                    policyApplicationDAO.updateStatus(app.getApplicationId(),
                            ApplicationStatus.COMPLETED, "Payment completed: " + savedPayment.getTransactionReference());
                }
            }

            notificationBO.sendNotification(
                    customerUserId,
                    "Life Insurance Policy Activated",
                    "Payment of INR " + amount + " succeeded (Ref: " + savedPayment.getTransactionReference()
                            + "). Policy Number " + customerPolicy.getPolicyNumber() + " is now ACTIVE."
            );
        } else {
            notificationBO.sendNotification(
                    customerUserId,
                    "Policy Payment Failed",
                    "Payment attempt of INR " + amount + " failed (Ref: "
                            + savedPayment.getTransactionReference() + "). Please retry."
            );
        }

        return savedPayment;
    }

    @Override
    public List<Payment> getCustomerPaymentHistory(Integer customerId) {
        return paymentDAO.findByCustomerId(customerId);
    }

    @Override
    public List<CustomerPolicy> getCustomerPurchasedPolicies(Integer customerId) {
        return customerPolicyDAO.findByCustomerId(customerId);
    }

    @Override
    public List<CustomerPolicy> getProviderSoldPolicies(Integer providerId) {
        return customerPolicyDAO.findByProviderId(providerId);
    }
}
