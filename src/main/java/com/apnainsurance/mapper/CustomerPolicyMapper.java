package com.apnainsurance.mapper;

import com.apnainsurance.dto.response.CustomerPolicyResponseDTO;
import com.apnainsurance.entity.CustomerPolicy;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class CustomerPolicyMapper {

    public CustomerPolicyResponseDTO toResponseDTO(CustomerPolicy cp) {
        if (cp == null) {
            return null;
        }
        CustomerPolicyResponseDTO dto = new CustomerPolicyResponseDTO();
        dto.setCustomerPolicyId(cp.getCustomerPolicyId());
        dto.setCustomerId(cp.getCustomerId());
        dto.setPolicyId(cp.getPolicyId());
        dto.setPolicyNumber(cp.getPolicyNumber());
        dto.setPurchaseDate(cp.getPurchaseDate());
        dto.setExpiryDate(cp.getExpiryDate());
        dto.setPremiumPaid(cp.getPremiumPaid());
        dto.setStatus(cp.getStatus());

        if (cp.getCustomer() != null) {
            dto.setCustomerName(cp.getCustomer().getFirstName() + " " + cp.getCustomer().getLastName());
        }
        if (cp.getPolicy() != null) {
            dto.setProductCode(cp.getPolicy().getProductCode());
            dto.setPolicyName(cp.getPolicy().getPolicyName());
            dto.setCoverageAmount(cp.getPolicy().getCoverageAmount());
            dto.setPremiumAmount(cp.getPolicy().getPremiumAmount());
            dto.setPremiumPaymentFrequency(cp.getPolicy().getPremiumPaymentFrequency());
            if (cp.getPolicy().getProvider() != null) {
                dto.setProviderName(cp.getPolicy().getProvider().getCompanyName());
            }
        }
        return dto;
    }

    public List<CustomerPolicyResponseDTO> toResponseDTOList(List<CustomerPolicy> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }
}
