package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.ClaimBO;
import com.apnainsurance.bo.interfaces.ClaimTrackingBO;
import com.apnainsurance.bo.interfaces.CustomerBO;
import com.apnainsurance.bo.interfaces.ProviderBO;
import com.apnainsurance.dto.request.ClaimRequestDTO;
import com.apnainsurance.dto.request.ClaimStatusUpdateDTO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.ClaimHistoryItemDTO;
import com.apnainsurance.dto.response.ClaimResponseDTO;
import com.apnainsurance.dto.response.ClaimTrackingResponseDTO;
import com.apnainsurance.entity.Claim;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.view.ClaimTrackingView;
import com.apnainsurance.mapper.ClaimMapper;
import com.apnainsurance.security.UserPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimBO claimBO;
    private final ClaimTrackingBO claimTrackingBO;
    private final CustomerBO customerBO;
    private final ProviderBO providerBO;
    private final ClaimMapper claimMapper;

    public ClaimController(ClaimBO claimBO, ClaimTrackingBO claimTrackingBO,
                           CustomerBO customerBO, ProviderBO providerBO, ClaimMapper claimMapper) {
        this.claimBO = claimBO;
        this.claimTrackingBO = claimTrackingBO;
        this.customerBO = customerBO;
        this.providerBO = providerBO;
        this.claimMapper = claimMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<ClaimResponseDTO>> submitClaim(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ClaimRequestDTO req) {
        Claim created = claimBO.submitClaim(principal.getUserId(), req.getCustomerPolicyId(),
                req.getClaimType(), req.getIncidentDate(), req.getClaimAmount(), req.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok("Claim submitted", claimMapper.toResponseDTO(created)));
    }

    @GetMapping("/my-claims")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<List<ClaimResponseDTO>>> myClaims(@AuthenticationPrincipal UserPrincipal principal) {
        Customer c = customerBO.getCustomerByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Claims fetched",
                claimMapper.toResponseDTOList(claimBO.getClaimsByCustomerId(c.getCustomerId()))));
    }

    @GetMapping("/my-tracking")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<List<ClaimTrackingView>>> myTracking(@AuthenticationPrincipal UserPrincipal principal) {
        Customer c = customerBO.getCustomerByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Tracking summary fetched",
                claimTrackingBO.getCustomerClaimTrackingSummary(c.getCustomerId())));
    }

    @GetMapping("/{claimId}")
    public ResponseEntity<ApiResponseDTO<ClaimResponseDTO>> getById(@PathVariable Integer claimId) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Claim details fetched",
                claimMapper.toResponseDTO(claimTrackingBO.getClaimWithFullTracking(claimId))));
    }

    @GetMapping("/{claimId}/tracking")
    public ResponseEntity<ApiResponseDTO<ClaimTrackingResponseDTO>> trackClaim(@PathVariable Integer claimId) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Claim milestones fetched",
                claimMapper.toTrackingResponseDTO(claimTrackingBO.getClaimWithFullTracking(claimId))));
    }

    @GetMapping("/{claimId}/history")
    public ResponseEntity<ApiResponseDTO<List<ClaimHistoryItemDTO>>> getHistory(@PathVariable Integer claimId) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Claim history fetched",
                claimMapper.toHistoryItemDTOList(claimTrackingBO.getClaimHistory(claimId))));
    }

    @GetMapping("/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<List<ClaimResponseDTO>>> providerClaims(@AuthenticationPrincipal UserPrincipal principal) {
        Provider p = providerBO.getProviderByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Provider claims fetched",
                claimMapper.toResponseDTOList(claimBO.getClaimsByProviderId(p.getProviderId()))));
    }

    @PatchMapping("/{claimId}/status")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<ClaimResponseDTO>> updateStatus(
            @PathVariable Integer claimId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ClaimStatusUpdateDTO req) {
        Claim updated = claimTrackingBO.updateClaimMilestone(claimId, principal.getUserId(), req.getStatus(), req.getComments());
        return ResponseEntity.ok(ApiResponseDTO.ok("Claim marked as " + updated.getStatus(), claimMapper.toResponseDTO(updated)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<List<ClaimResponseDTO>>> getAllForAdmin() {
        return ResponseEntity.ok(ApiResponseDTO.ok("All claims fetched", claimMapper.toResponseDTOList(claimBO.getAllClaims())));
    }
}
