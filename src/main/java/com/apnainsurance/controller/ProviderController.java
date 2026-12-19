package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.DocumentBO;
import com.apnainsurance.bo.interfaces.ProviderBO;
import com.apnainsurance.dto.request.ProviderApprovalDTO;
import com.apnainsurance.dto.request.ProviderUpdateRequestDTO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.ProviderResponseDTO;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.ApprovalStatus;
import com.apnainsurance.mapper.ProviderMapper;
import com.apnainsurance.security.UserPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/providers")
public class ProviderController {

    private final ProviderBO providerBO;
    private final DocumentBO documentBO;
    private final ProviderMapper providerMapper;

    public ProviderController(ProviderBO providerBO, DocumentBO documentBO, ProviderMapper providerMapper) {
        this.providerBO = providerBO;
        this.documentBO = documentBO;
        this.providerMapper = providerMapper;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<ProviderResponseDTO>> getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        Provider p = providerBO.getProviderByUserId(principal.getUserId());
        p.setLicenseDocuments(documentBO.getProviderDocumentMetadata(p.getProviderId()));
        return ResponseEntity.ok(ApiResponseDTO.ok("Provider profile fetched", providerMapper.toResponseDTO(p)));
    }

    @PutMapping("/{providerId}")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<ProviderResponseDTO>> updateProfile(
            @PathVariable Integer providerId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProviderUpdateRequestDTO req) {
        Provider updated = providerBO.updateProviderProfile(providerId, principal.getUserId(),
                req.getCompanyName(), req.getContactNumber(), req.getCompanyAddress(), req.getWebsiteUrl());
        return ResponseEntity.ok(ApiResponseDTO.ok("Provider updated", providerMapper.toResponseDTO(updated)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<List<ProviderResponseDTO>>> getAll(@RequestParam(required = false) ApprovalStatus status) {
        List<Provider> list = status != null ? providerBO.getProvidersByApprovalStatus(status) : providerBO.getAllProviders();
        return ResponseEntity.ok(ApiResponseDTO.ok("Providers fetched", providerMapper.toResponseDTOList(list)));
    }

    @GetMapping("/{providerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROVIDER')")
    public ResponseEntity<ApiResponseDTO<ProviderResponseDTO>> getById(@PathVariable Integer providerId) {
        Provider p = providerBO.getProviderById(providerId);
        p.setLicenseDocuments(documentBO.getProviderDocumentMetadata(providerId));
        return ResponseEntity.ok(ApiResponseDTO.ok("Provider fetched", providerMapper.toResponseDTO(p)));
    }

    @PatchMapping("/{providerId}/approval")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<ProviderResponseDTO>> reviewProvider(
            @PathVariable Integer providerId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProviderApprovalDTO req) {
        Provider reviewed = providerBO.reviewProviderRegistration(providerId, principal.getUserId(), req.getDecision(), req.getRejectionReason());
        return ResponseEntity.ok(ApiResponseDTO.ok("Provider marked as " + reviewed.getApprovalStatus(), providerMapper.toResponseDTO(reviewed)));
    }
}
