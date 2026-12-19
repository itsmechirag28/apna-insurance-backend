package com.apnainsurance.mapper;

import com.apnainsurance.dto.response.ClaimHistoryItemDTO;
import com.apnainsurance.dto.response.ClaimResponseDTO;
import com.apnainsurance.dto.response.ClaimTrackingResponseDTO;
import com.apnainsurance.entity.Claim;
import com.apnainsurance.entity.ClaimStatusHistory;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ClaimMapper {

    private final DocumentMapper documentMapper;

    public ClaimMapper(DocumentMapper documentMapper) {
        this.documentMapper = documentMapper;
    }

    public ClaimHistoryItemDTO toHistoryItemDTO(ClaimStatusHistory history) {
        if (history == null) {
            return null;
        }
        return new ClaimHistoryItemDTO(
                history.getHistoryId(),
                history.getStatus(),
                history.getComments(),
                history.getUpdatedAt()
        );
    }

    public List<ClaimHistoryItemDTO> toHistoryItemDTOList(List<ClaimStatusHistory> historyList) {
        if (historyList == null || historyList.isEmpty()) {
            return Collections.emptyList();
        }
        return historyList.stream().map(this::toHistoryItemDTO).collect(Collectors.toList());
    }

    public ClaimResponseDTO toResponseDTO(Claim claim) {
        if (claim == null) {
            return null;
        }
        ClaimResponseDTO dto = new ClaimResponseDTO();
        dto.setClaimId(claim.getClaimId());
        dto.setCustomerPolicyId(claim.getCustomerPolicyId());
        dto.setClaimType(claim.getClaimType());
        dto.setIncidentDate(claim.getIncidentDate());
        dto.setClaimAmount(claim.getClaimAmount());
        dto.setDescription(claim.getDescription());
        dto.setProviderRemarks(claim.getProviderRemarks());
        dto.setSubmissionDate(claim.getSubmissionDate());
        dto.setStatus(claim.getStatus());
        dto.setPaymentStatus(claim.getPaymentStatus());

        if (claim.getCustomerPolicy() != null) {
            dto.setPolicyNumber(claim.getCustomerPolicy().getPolicyNumber());
            dto.setCustomerId(claim.getCustomerPolicy().getCustomerId());
            if (claim.getCustomerPolicy().getCustomer() != null) {
                dto.setCustomerName(claim.getCustomerPolicy().getCustomer().getFirstName()
                        + " " + claim.getCustomerPolicy().getCustomer().getLastName());
            }
            if (claim.getCustomerPolicy().getPolicy() != null) {
                dto.setPolicyName(claim.getCustomerPolicy().getPolicy().getPolicyName());
                if (claim.getCustomerPolicy().getPolicy().getProvider() != null) {
                    dto.setProviderName(claim.getCustomerPolicy().getPolicy().getProvider().getCompanyName());
                }
            }
        }

        dto.setStatusHistory(toHistoryItemDTOList(claim.getStatusHistory()));
        dto.setDocuments(documentMapper.toResponseDTOList(claim.getClaimDocuments()));
        return dto;
    }

    public List<ClaimResponseDTO> toResponseDTOList(List<Claim> claims) {
        if (claims == null || claims.isEmpty()) {
            return Collections.emptyList();
        }
        return claims.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    public ClaimTrackingResponseDTO toTrackingResponseDTO(Claim claim) {
        if (claim == null) {
            return null;
        }
        ClaimTrackingResponseDTO dto = new ClaimTrackingResponseDTO();
        dto.setClaimId(claim.getClaimId());
        dto.setClaimType(claim.getClaimType());
        dto.setClaimAmount(claim.getClaimAmount());
        dto.setSubmissionDate(claim.getSubmissionDate());
        dto.setCurrentStatus(claim.getStatus());
        dto.setPaymentStatus(claim.getPaymentStatus());

        if (claim.getCustomerPolicy() != null) {
            dto.setPolicyNumber(claim.getCustomerPolicy().getPolicyNumber());
            if (claim.getCustomerPolicy().getPolicy() != null) {
                dto.setPolicyName(claim.getCustomerPolicy().getPolicy().getPolicyName());
            }
        }
        dto.setMilestones(toHistoryItemDTOList(claim.getStatusHistory()));
        return dto;
    }
}
