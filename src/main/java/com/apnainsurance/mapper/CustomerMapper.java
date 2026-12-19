package com.apnainsurance.mapper;

import com.apnainsurance.dto.response.CustomerResponseDTO;
import com.apnainsurance.dto.response.RecommendationResponseDTO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.Recommendation;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerResponseDTO toResponseDTO(Customer customer) {
        if (customer == null) {
            return null;
        }
        CustomerResponseDTO dto = new CustomerResponseDTO();
        dto.setCustomerId(customer.getCustomerId());
        dto.setUserId(customer.getUserId());
        dto.setFirstName(customer.getFirstName());
        dto.setLastName(customer.getLastName());
        dto.setMobile(customer.getMobile());
        dto.setDob(customer.getDob());
        dto.setGender(customer.getGender());
        dto.setAddress(customer.getAddress());

        if (customer.getUser() != null) {
            dto.setEmail(customer.getUser().getEmail());
            dto.setAccountStatus(customer.getUser().getStatus());
            dto.setCreatedAt(customer.getUser().getCreatedAt());
        }
        return dto;
    }

    public List<CustomerResponseDTO> toResponseDTOList(List<Customer> customers) {
        if (customers == null || customers.isEmpty()) {
            return Collections.emptyList();
        }
        return customers.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    public RecommendationResponseDTO toRecommendationDTO(Recommendation rec) {
        if (rec == null) {
            return null;
        }
        RecommendationResponseDTO dto = new RecommendationResponseDTO();
        dto.setRecommendationId(rec.getRecommendationId());
        dto.setCustomerId(rec.getCustomerId());
        dto.setPolicyId(rec.getPolicyId());
        dto.setRecommendationReason(rec.getRecommendationReason());

        if (rec.getPolicy() != null) {
            dto.setProductCode(rec.getPolicy().getProductCode());
            dto.setPolicyName(rec.getPolicy().getPolicyName());
            dto.setCoverageAmount(rec.getPolicy().getCoverageAmount());
            dto.setPremiumAmount(rec.getPolicy().getPremiumAmount());
            if (rec.getPolicy().getProvider() != null) {
                dto.setProviderName(rec.getPolicy().getProvider().getCompanyName());
            }
        }
        return dto;
    }

    public List<RecommendationResponseDTO> toRecommendationDTOList(List<Recommendation> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(this::toRecommendationDTO).collect(Collectors.toList());
    }
}
