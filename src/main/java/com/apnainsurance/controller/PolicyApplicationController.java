package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.CustomerBO;
import com.apnainsurance.bo.interfaces.DocumentBO;
import com.apnainsurance.bo.interfaces.PolicyApplicationBO;
import com.apnainsurance.bo.interfaces.ProviderBO;
import com.apnainsurance.dto.request.PolicyApplicationRequestDTO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.PolicyApplicationResponseDTO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.PolicyApplication;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.ApplicationStatus;
import com.apnainsurance.mapper.PolicyApplicationMapper;
import com.apnainsurance.security.UserPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
public class PolicyApplicationController {

    private final PolicyApplicationBO applicationBO;
    private final CustomerBO customerBO;
    private final ProviderBO providerBO;
    private final DocumentBO documentBO;
    private final PolicyApplicationMapper mapper;

    public PolicyApplicationController(PolicyApplicationBO applicationBO, CustomerBO customerBO,
                                       ProviderBO providerBO, DocumentBO documentBO, PolicyApplicationMapper mapper) {
        this.applicationBO = applicationBO;
        this.customerBO = customerBO;
        this.providerBO = providerBO;
        this.documentBO = documentBO;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<PolicyApplicationResponseDTO>> apply(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PolicyApplicationRequestDTO req) {
        PolicyApplication created = applicationBO.applyForPolicy(principal.getUserId(), req.getPolicyId(), req.getRemarks());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok("Application submitted", mapper.toResponseDTO(created)));
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<List<PolicyApplicationResponseDTO>>> myApplications(@AuthenticationPrincipal UserPrincipal principal) {
        Customer c = customerBO.getCustomerByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Applications fetched",
                mapper.toResponseDTOList(applicationBO.getApplicationsByCustomerId(c.getCustomerId()))));
    }

    @GetMapping("/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<List<PolicyApplicationResponseDTO>>> providerApplications(@AuthenticationPrincipal UserPrincipal principal) {
        Provider p = providerBO.getProviderByUserId(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Provider applications fetched",
                mapper.toResponseDTOList(applicationBO.getApplicationsByProviderId(p.getProviderId()))));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<ApiResponseDTO<PolicyApplicationResponseDTO>> getById(@PathVariable Integer applicationId) {
        PolicyApplication app = applicationBO.getApplicationById(applicationId);
        app.setApplicationDocuments(documentBO.getApplicationDocumentMetadata(applicationId));
        return ResponseEntity.ok(ApiResponseDTO.ok("Application fetched", mapper.toResponseDTO(app)));
    }

    @PatchMapping("/{applicationId}/status")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<PolicyApplicationResponseDTO>> updateStatus(
            @PathVariable Integer applicationId,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam ApplicationStatus status,
            @RequestParam(required = false) String remarks) {
        PolicyApplication updated = applicationBO.updateApplicationStatus(applicationId, principal.getUserId(), status, remarks);
        return ResponseEntity.ok(ApiResponseDTO.ok("Status updated", mapper.toResponseDTO(updated)));
    }
}
