package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.PolicyBO;
import com.apnainsurance.bo.interfaces.PolicyComparisonBO;
import com.apnainsurance.bo.interfaces.ProviderBO;
import com.apnainsurance.dto.request.PolicyApprovalDTO;
import com.apnainsurance.dto.request.PolicyComparisonRequestDTO;
import com.apnainsurance.dto.request.PolicyRequestDTO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.PolicyComparisonResponseDTO;
import com.apnainsurance.dto.response.PolicyResponseDTO;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.mapper.PolicyMapper;
import com.apnainsurance.security.UserPrincipal;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyBO policyBO;
    private final PolicyComparisonBO policyComparisonBO;
    private final ProviderBO providerBO;
    private final PolicyMapper policyMapper;

    public PolicyController(PolicyBO policyBO, PolicyComparisonBO policyComparisonBO,
                            ProviderBO providerBO, PolicyMapper policyMapper) {
        this.policyBO = policyBO;
        this.policyComparisonBO = policyComparisonBO;
        this.providerBO = providerBO;
        this.policyMapper = policyMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<PolicyResponseDTO>> createPolicy(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PolicyRequestDTO req) {
        Policy created = policyBO.createLifeInsurancePolicy(principal.getUserId(), policyMapper.toEntity(req));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok("Life Insurance policy submitted for approval", policyMapper.toResponseDTO(created)));
    }

    @PutMapping("/{policyId}")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<PolicyResponseDTO>> updatePolicy(
            @PathVariable Integer policyId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PolicyRequestDTO req) {
        Policy updated = policyBO.updateLifeInsurancePolicy(policyId, principal.getUserId(), policyMapper.toEntity(req));
        return ResponseEntity.ok(ApiResponseDTO.ok("Policy updated", policyMapper.toResponseDTO(updated)));
    }

    @GetMapping("/provider/my-policies")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<List<PolicyResponseDTO>>> getMyPolicies(@AuthenticationPrincipal UserPrincipal principal) {
        Provider p = providerBO.getProviderByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Provider policies fetched",
                policyMapper.toResponseDTOList(policyBO.getPoliciesByProviderId(p.getProviderId()))));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponseDTO<List<PolicyResponseDTO>>> getActivePolicies() {
        return ResponseEntity.ok(ApiResponseDTO.ok("Active Life Insurance policies fetched",
                policyMapper.toResponseDTOList(policyBO.getActiveLifeInsurancePolicies())));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponseDTO<List<PolicyResponseDTO>>> searchPolicies(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal maxPremium,
            @RequestParam(required = false) BigDecimal minCoverage,
            @RequestParam(required = false) Integer age) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Filtered policies fetched",
                policyMapper.toResponseDTOList(policyBO.searchActivePolicies(keyword, maxPremium, minCoverage, age))));
    }

    @PostMapping("/compare")
    public ResponseEntity<ApiResponseDTO<PolicyComparisonResponseDTO>> comparePolicies(
            @Valid @RequestBody PolicyComparisonRequestDTO req) {
        List<Policy> compared = policyComparisonBO.comparePolicies(req.getPolicyIds());
        return ResponseEntity.ok(ApiResponseDTO.ok("Comparison generated", policyMapper.toComparisonResponseDTO(compared)));
    }

    @GetMapping("/{policyId}")
    public ResponseEntity<ApiResponseDTO<PolicyResponseDTO>> getById(@PathVariable Integer policyId) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Policy fetched", policyMapper.toResponseDTO(policyBO.getPolicyById(policyId))));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<List<PolicyResponseDTO>>> getAllForAdmin() {
        return ResponseEntity.ok(ApiResponseDTO.ok("All policies fetched", policyMapper.toResponseDTOList(policyBO.getAllPolicies())));
    }

    @PatchMapping("/{policyId}/approval")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<PolicyResponseDTO>> approvePolicy(
            @PathVariable Integer policyId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PolicyApprovalDTO req) {
        Policy reviewed = policyBO.reviewPolicyByAdmin(policyId, principal.getUserId(), req.getDecision(), req.getRemarks());
        return ResponseEntity.ok(ApiResponseDTO.ok("Policy marked as " + reviewed.getStatus(), policyMapper.toResponseDTO(reviewed)));
    }
}
