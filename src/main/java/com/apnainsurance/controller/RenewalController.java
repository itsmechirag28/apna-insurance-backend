package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.CustomerBO;
import com.apnainsurance.bo.interfaces.ProviderBO;
import com.apnainsurance.bo.interfaces.RenewalBO;
import com.apnainsurance.dto.request.RenewalDecisionDTO;
import com.apnainsurance.dto.request.RenewalRequestDTO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.DueRenewalResponseDTO;
import com.apnainsurance.dto.response.RenewalResponseDTO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.Renewal;
import com.apnainsurance.mapper.RenewalMapper;
import com.apnainsurance.security.UserPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/renewals")
public class RenewalController {

    private final RenewalBO renewalBO;
    private final CustomerBO customerBO;
    private final ProviderBO providerBO;
    private final RenewalMapper renewalMapper;

    public RenewalController(RenewalBO renewalBO, CustomerBO customerBO,
                             ProviderBO providerBO, RenewalMapper renewalMapper) {
        this.renewalBO = renewalBO;
        this.customerBO = customerBO;
        this.providerBO = providerBO;
        this.renewalMapper = renewalMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<RenewalResponseDTO>> requestRenewal(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RenewalRequestDTO req) {
        Renewal created = renewalBO.requestPolicyRenewal(principal.getUserId(), req.getCustomerPolicyId(), req.getRemarks());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok("Renewal requested", renewalMapper.toResponseDTO(created)));
    }

    @GetMapping("/my-renewals")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<List<RenewalResponseDTO>>> myRenewals(@AuthenticationPrincipal UserPrincipal principal) {
        Customer c = customerBO.getCustomerByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Renewals fetched",
                renewalMapper.toResponseDTOList(renewalBO.getRenewalsByCustomerId(c.getCustomerId()))));
    }

    @GetMapping("/due")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<List<DueRenewalResponseDTO>>> dueRenewals(@AuthenticationPrincipal UserPrincipal principal) {
        Customer c = customerBO.getCustomerByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Due renewals fetched",
                renewalMapper.toDueRenewalDTOList(renewalBO.getDueRenewalsForCustomer(c.getCustomerId()))));
    }

    @GetMapping("/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<List<RenewalResponseDTO>>> providerRenewals(@AuthenticationPrincipal UserPrincipal principal) {
        Provider p = providerBO.getProviderByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Provider renewals fetched",
                renewalMapper.toResponseDTOList(renewalBO.getRenewalsByProviderId(p.getProviderId()))));
    }

    @PatchMapping("/{renewalId}/decision")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<RenewalResponseDTO>> decideRenewal(
            @PathVariable Integer renewalId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RenewalDecisionDTO req) {
        Renewal updated = renewalBO.decideRenewalRequest(renewalId, principal.getUserId(), req.getDecision(), req.getRemarks());
        return ResponseEntity.ok(ApiResponseDTO.ok("Renewal marked as " + updated.getStatus(), renewalMapper.toResponseDTO(updated)));
    }
}
