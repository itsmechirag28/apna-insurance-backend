package com.apnainsurance.entity;

import com.apnainsurance.enums.PaymentStatus;
import com.apnainsurance.enums.PaymentType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Payment {

    private Integer paymentId;
    private Integer customerId;
    private Integer customerPolicyId;
    private BigDecimal amount;
    private PaymentType paymentType;
    private PaymentStatus paymentStatus;
    private String transactionReference;
    private LocalDateTime paymentDate;
    private Customer customer;
    private CustomerPolicy customerPolicy;

    public Payment() {
    }

    public Payment(Integer paymentId, Integer customerId, Integer customerPolicyId,
                   BigDecimal amount, PaymentType paymentType, PaymentStatus paymentStatus,
                   String transactionReference, LocalDateTime paymentDate) {
        this.paymentId = paymentId;
        this.customerId = customerId;
        this.customerPolicyId = customerPolicyId;
        this.amount = amount;
        this.paymentType = paymentType;
        this.paymentStatus = paymentStatus;
        this.transactionReference = transactionReference;
        this.paymentDate = paymentDate;
    }

    public Integer getPaymentId() { return paymentId; }
    public void setPaymentId(Integer paymentId) { this.paymentId = paymentId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public Integer getCustomerPolicyId() { return customerPolicyId; }
    public void setCustomerPolicyId(Integer customerPolicyId) { this.customerPolicyId = customerPolicyId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public PaymentType getPaymentType() { return paymentType; }
    public void setPaymentType(PaymentType paymentType) { this.paymentType = paymentType; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (customer != null && customer.getCustomerId() != null) {
            this.customerId = customer.getCustomerId();
        }
    }
    public CustomerPolicy getCustomerPolicy() { return customerPolicy; }
    public void setCustomerPolicy(CustomerPolicy customerPolicy) {
        this.customerPolicy = customerPolicy;
        if (customerPolicy != null && customerPolicy.getCustomerPolicyId() != null) {
            this.customerPolicyId = customerPolicy.getCustomerPolicyId();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Payment payment)) return false;
        return Objects.equals(paymentId, payment.paymentId) && Objects.equals(transactionReference, payment.transactionReference);
    }

    @Override
    public int hashCode() { return Objects.hash(paymentId, transactionReference); }

    @Override
    public String toString() {
        return "Payment{paymentId=" + paymentId + ", customerId=" + customerId + ", amount=" + amount + ", paymentType=" + paymentType + ", paymentStatus=" + paymentStatus + ", transactionReference='" + transactionReference + "'}";
    }
}
