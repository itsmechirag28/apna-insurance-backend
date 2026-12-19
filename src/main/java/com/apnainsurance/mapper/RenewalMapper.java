package com.apnainsurance.mapper;

import com.apnainsurance.dto.response.DueRenewalResponseDTO;
import com.apnainsurance.dto.response.RenewalResponseDTO;
import com.apnainsurance.entity.Renewal;
import com.apnainsurance.entity.view.DueRenewalView;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class RenewalMapper {

    public RenewalResponseDTO toResponseDTO(Renewal renewal) {
        if (renewal == null) {
            return null;
        }
        RenewalResponseDTO dto = new RenewalResponseDTO();
        dto.setRenewalId(renewal.getRenewalId());
        dto.setCustomerPolicyId(renewal.getCustomerPolicyId());
        dto.setRenewalPremium(renewal.getRenewalPremium());
        dto.setRenewalDate(renewal.getRenewalDate());
        dto.setStatus(renewal.getStatus());
        dto.setRemarks(renewal.getRemarks());

        if (renewal.getCustomerPolicy() != null) {
            dto.setPolicyNumber(renewal.getCustomerPolicy().getPolicyNumber());
            dto.setCustomerId(renewal.getCustomerPolicy().getCustomerId());
            dto.setCurrentExpiryDate(renewal.getCustomerPolicy().getExpiryDate());
            if (renewal.getCustomerPolicy().getCustomer() != null) {
                dto.setCustomerName(renewal.getCustomerPolicy().getCustomer().getFirstName()
                        + " " + renewal.getCustomerPolicy().getCustomer().getLastName());
            }
            if (renewal.getCustomerPolicy().getPolicy() != null) {
                dto.setPolicyName(renewal.getCustomerPolicy().getPolicy().getPolicyName());
            }
        }
        return dto;
    }

    public List<RenewalResponseDTO> toResponseDTOList(List<Renewal> renewals) {
        if (renewals == null || renewals.isEmpty()) {
            return Collections.emptyList();
        }
        return renewals.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    public DueRenewalResponseDTO toDueRenewalDTO(DueRenewalView view) {
        if (view == null) {
            return null;
        }
        DueRenewalResponseDTO dto = new DueRenewalResponseDTO();
        dto.setCustomerPolicyId(view.getCustomerPolicyId());
        dto.setPolicyNumber(view.getPolicyNumber());
        dto.setCustomerId(view.getCustomerId());
        dto.setCustomerName(view.getCustomerName());
        dto.setPolicyName(view.getPolicyName());
        dto.setExpiryDate(view.getExpiryDate());
        return dto;
    }

    public List<DueRenewalResponseDTO> toDueRenewalDTOList(List<DueRenewalView> views) {
        if (views == null || views.isEmpty()) {
            return Collections.emptyList();
        }
        return views.stream().map(this::toDueRenewalDTO).collect(Collectors.toList());
    }
}
