package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.CustomerBO;
import com.apnainsurance.bo.interfaces.PaymentBO;
import com.apnainsurance.bo.interfaces.ProviderBO;
import com.apnainsurance.dto.request.PaymentRequestDTO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.CustomerPolicyResponseDTO;
import com.apnainsurance.dto.response.PaymentResponseDTO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.Payment;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.mapper.CustomerPolicyMapper;
import com.apnainsurance.mapper.PaymentMapper;
import com.apnainsurance.security.UserPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentBO paymentBO;
    private final CustomerBO customerBO;
    private final ProviderBO providerBO;
    private final PaymentMapper paymentMapper;
    private final CustomerPolicyMapper customerPolicyMapper;

    public PaymentController(PaymentBO paymentBO, CustomerBO customerBO, ProviderBO providerBO,
                             PaymentMapper paymentMapper, CustomerPolicyMapper customerPolicyMapper) {
        this.paymentBO = paymentBO;
        this.customerBO = customerBO;
        this.providerBO = providerBO;
        this.paymentMapper = paymentMapper;
        this.customerPolicyMapper = customerPolicyMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<PaymentResponseDTO>> processPayment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PaymentRequestDTO req) {
        Payment payment = paymentBO.processPolicyPayment(principal.getUserId(),
                req.getCustomerPolicyId(), req.getAmount(), req.getPaymentType(), req.isSimulateSuccess());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok("Payment status: " + payment.getPaymentStatus(), paymentMapper.toResponseDTO(payment)));
    }

    @GetMapping("/my-history")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<List<PaymentResponseDTO>>> myHistory(@AuthenticationPrincipal UserPrincipal principal) {
        Customer c = customerBO.getCustomerByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Payment history fetched",
                paymentMapper.toResponseDTOList(paymentBO.getCustomerPaymentHistory(c.getCustomerId()))));
    }

    @GetMapping("/my-policies")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<List<CustomerPolicyResponseDTO>>> myPolicies(@AuthenticationPrincipal UserPrincipal principal) {
        Customer c = customerBO.getCustomerByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Purchased policies fetched",
                customerPolicyMapper.toResponseDTOList(paymentBO.getCustomerPurchasedPolicies(c.getCustomerId()))));
    }

    @GetMapping("/provider/sold-policies")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<List<CustomerPolicyResponseDTO>>> soldPolicies(@AuthenticationPrincipal UserPrincipal principal) {
        Provider p = providerBO.getProviderByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Sold policies fetched",
                customerPolicyMapper.toResponseDTOList(paymentBO.getProviderSoldPolicies(p.getProviderId()))));
    }
}
