package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Payment;
import com.apnainsurance.enums.PaymentType;
import java.math.BigDecimal;
import java.util.List;
public interface PaymentBO {
    Payment processPolicyPayment(Integer customerUserId, Integer customerPolicyId, BigDecimal amount, PaymentType paymentType, boolean simulateSuccess);
    List<Payment> getCustomerPaymentHistory(Integer customerId);
    List<CustomerPolicy> getCustomerPurchasedPolicies(Integer customerId);
    List<CustomerPolicy> getProviderSoldPolicies(Integer providerId);
}
