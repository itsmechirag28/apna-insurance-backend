package com.apnainsurance.mapper;

import com.apnainsurance.dto.response.PolicyApplicationResponseDTO;
import com.apnainsurance.entity.PolicyApplication;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class PolicyApplicationMapper {

    private final DocumentMapper documentMapper;

    public PolicyApplicationMapper(DocumentMapper documentMapper) {
        this.documentMapper = documentMapper;
    }

    public PolicyApplicationResponseDTO toResponseDTO(PolicyApplication app) {
        if (app == null) {
            return null;
        }
        PolicyApplicationResponseDTO dto = new PolicyApplicationResponseDTO();
        dto.setApplicationId(app.getApplicationId());
        dto.setCustomerId(app.getCustomerId());
        dto.setPolicyId(app.getPolicyId());
        dto.setApplicationDate(app.getApplicationDate());
        dto.setStatus(app.getStatus());
        dto.setRemarks(app.getRemarks());

        if (app.getCustomer() != null) {
            dto.setCustomerName(app.getCustomer().getFirstName() + " " + app.getCustomer().getLastName());
        }
        if (app.getPolicy() != null) {
            dto.setProductCode(app.getPolicy().getProductCode());
            dto.setPolicyName(app.getPolicy().getPolicyName());
            if (app.getPolicy().getProvider() != null) {
                dto.setProviderName(app.getPolicy().getProvider().getCompanyName());
            }
        }
        dto.setDocuments(documentMapper.toResponseDTOList(app.getApplicationDocuments()));
        return dto;
    }

    public List<PolicyApplicationResponseDTO> toResponseDTOList(List<PolicyApplication> apps) {
        if (apps == null || apps.isEmpty()) {
            return Collections.emptyList();
        }
        return apps.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }
}
