package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.Payment;
import com.apnainsurance.enums.PaymentStatus;
import java.util.List;
import java.util.Optional;

public interface PaymentDAO extends BaseDAO<Payment, Integer> {
    Optional<Payment> findByTransactionReference(String transactionReference);
    List<Payment> findByCustomerId(Integer customerId);
    List<Payment> findByCustomerPolicyId(Integer customerPolicyId);
    boolean updatePaymentStatus(Integer paymentId, PaymentStatus status);
}
