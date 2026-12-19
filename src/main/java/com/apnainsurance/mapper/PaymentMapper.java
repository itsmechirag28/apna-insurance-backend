package com.apnainsurance.mapper;

import com.apnainsurance.dto.response.PaymentResponseDTO;
import com.apnainsurance.entity.Payment;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponseDTO toResponseDTO(Payment payment) {
        if (payment == null) {
            return null;
        }
        PaymentResponseDTO dto = new PaymentResponseDTO();
        dto.setPaymentId(payment.getPaymentId());
        dto.setCustomerId(payment.getCustomerId());
        dto.setCustomerPolicyId(payment.getCustomerPolicyId());
        dto.setAmount(payment.getAmount());
        dto.setPaymentType(payment.getPaymentType());
        dto.setPaymentStatus(payment.getPaymentStatus());
        dto.setTransactionReference(payment.getTransactionReference());
        dto.setPaymentDate(payment.getPaymentDate());

        if (payment.getCustomer() != null) {
            dto.setCustomerName(payment.getCustomer().getFirstName() + " " + payment.getCustomer().getLastName());
        }
        if (payment.getCustomerPolicy() != null) {
            dto.setPolicyNumber(payment.getCustomerPolicy().getPolicyNumber());
            if (payment.getCustomerPolicy().getPolicy() != null) {
                dto.setPolicyName(payment.getCustomerPolicy().getPolicy().getPolicyName());
            }
        }
        return dto;
    }

    public List<PaymentResponseDTO> toResponseDTOList(List<Payment> payments) {
        if (payments == null || payments.isEmpty()) {
            return Collections.emptyList();
        }
        return payments.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }
}
