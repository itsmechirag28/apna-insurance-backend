package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.CustomerBO;
import com.apnainsurance.dto.request.CustomerUpdateRequestDTO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.CustomerResponseDTO;
import com.apnainsurance.dto.response.RecommendationResponseDTO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.mapper.CustomerMapper;
import com.apnainsurance.security.UserPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerBO customerBO;
    private final CustomerMapper customerMapper;

    public CustomerController(CustomerBO customerBO, CustomerMapper customerMapper) {
        this.customerBO = customerBO;
        this.customerMapper = customerMapper;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<CustomerResponseDTO>> getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        Customer c = customerBO.getCustomerByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Profile fetched", customerMapper.toResponseDTO(c)));
    }

    @PutMapping("/{customerId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<CustomerResponseDTO>> updateProfile(
            @PathVariable Integer customerId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CustomerUpdateRequestDTO req) {
        Customer updated = customerBO.updateCustomerProfile(customerId, principal.getUserId(),
                req.getFirstName(), req.getLastName(), req.getMobile(), req.getDob(), req.getGender(), req.getAddress());
        return ResponseEntity.ok(ApiResponseDTO.ok("Profile updated", customerMapper.toResponseDTO(updated)));
    }

    @GetMapping("/me/recommendations")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<List<RecommendationResponseDTO>>> getRecommendations(@AuthenticationPrincipal UserPrincipal principal) {
        Customer c = customerBO.getCustomerByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Recommendations fetched",
                customerMapper.toRecommendationDTOList(customerBO.getRecommendationsForCustomer(c.getCustomerId()))));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<List<CustomerResponseDTO>>> getAllCustomers() {
        return ResponseEntity.ok(ApiResponseDTO.ok("Customers fetched", customerMapper.toResponseDTOList(customerBO.getAllCustomers())));
    }

    @GetMapping("/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROVIDER')")
    public ResponseEntity<ApiResponseDTO<CustomerResponseDTO>> getById(@PathVariable Integer customerId) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Customer fetched", customerMapper.toResponseDTO(customerBO.getCustomerById(customerId))));
    }
}
