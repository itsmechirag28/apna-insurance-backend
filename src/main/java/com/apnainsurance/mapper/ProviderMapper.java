package com.apnainsurance.mapper;

import com.apnainsurance.dto.response.ProviderResponseDTO;
import com.apnainsurance.entity.Provider;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ProviderMapper {

    private final DocumentMapper documentMapper;

    public ProviderMapper(DocumentMapper documentMapper) {
        this.documentMapper = documentMapper;
    }

    public ProviderResponseDTO toResponseDTO(Provider provider) {
        if (provider == null) {
            return null;
        }
        ProviderResponseDTO dto = new ProviderResponseDTO();
        dto.setProviderId(provider.getProviderId());
        dto.setUserId(provider.getUserId());
        dto.setCompanyName(provider.getCompanyName());
        dto.setRegistrationNo(provider.getRegistrationNo());
        dto.setGstNo(provider.getGstNo());
        dto.setContactNumber(provider.getContactNumber());
        dto.setCompanyAddress(provider.getCompanyAddress());
        dto.setWebsiteUrl(provider.getWebsiteUrl());
        dto.setApprovalStatus(provider.getApprovalStatus());
        dto.setRejectionReason(provider.getRejectionReason());
        dto.setCreatedAt(provider.getCreatedAt());

        if (provider.getUser() != null) {
            dto.setEmail(provider.getUser().getEmail());
        }
        dto.setLicenseDocuments(documentMapper.toResponseDTOList(provider.getLicenseDocuments()));
        return dto;
    }

    public List<ProviderResponseDTO> toResponseDTOList(List<Provider> providers) {
        if (providers == null || providers.isEmpty()) {
            return Collections.emptyList();
        }
        return providers.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }
}
