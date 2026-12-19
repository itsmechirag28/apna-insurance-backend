package com.apnainsurance.mapper;

import com.apnainsurance.dto.request.PolicyRequestDTO;
import com.apnainsurance.dto.response.PolicyComparisonResponseDTO;
import com.apnainsurance.dto.response.PolicyResponseDTO;
import com.apnainsurance.entity.Policy;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class PolicyMapper {

    public Policy toEntity(PolicyRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Policy policy = new Policy();
        policy.setCategoryId(1);
        policy.setProductCode(dto.getProductCode());
        policy.setPolicyName(dto.getPolicyName());
        policy.setCoverageAmount(dto.getCoverageAmount());
        policy.setMinSumInsured(dto.getMinSumInsured());
        policy.setMaxSumInsured(dto.getMaxSumInsured());
        policy.setPremiumAmount(dto.getPremiumAmount());
        policy.setPremiumPaymentFrequency(dto.getPremiumPaymentFrequency());
        policy.setDurationMonths(dto.getDurationMonths());
        policy.setMinAge(dto.getMinAge());
        policy.setMaxAge(dto.getMaxAge());
        policy.setDescription(dto.getDescription());
        policy.setEligibilityCriteria(dto.getEligibilityCriteria());
        policy.setKeyBenefits(dto.getKeyBenefits());
        policy.setCoverageDetails(dto.getCoverageDetails());
        policy.setExclusions(dto.getExclusions());
        policy.setTermsConditions(dto.getTermsConditions());
        return policy;
    }

    public PolicyResponseDTO toResponseDTO(Policy policy) {
        if (policy == null) {
            return null;
        }
        PolicyResponseDTO dto = new PolicyResponseDTO();
        dto.setPolicyId(policy.getPolicyId());
        dto.setProviderId(policy.getProviderId());
        dto.setCategoryId(policy.getCategoryId() != null ? policy.getCategoryId() : 1);
        dto.setCategoryName(policy.getCategory() != null
                ? policy.getCategory().getCategoryName() : "Life Insurance");
        dto.setProductCode(policy.getProductCode());
        dto.setPolicyName(policy.getPolicyName());
        dto.setCoverageAmount(policy.getCoverageAmount());
        dto.setMinSumInsured(policy.getMinSumInsured());
        dto.setMaxSumInsured(policy.getMaxSumInsured());
        dto.setPremiumAmount(policy.getPremiumAmount());
        dto.setPremiumPaymentFrequency(policy.getPremiumPaymentFrequency());
        dto.setDurationMonths(policy.getDurationMonths());
        dto.setMinAge(policy.getMinAge());
        dto.setMaxAge(policy.getMaxAge());
        dto.setDescription(policy.getDescription());
        dto.setEligibilityCriteria(policy.getEligibilityCriteria());
        dto.setKeyBenefits(policy.getKeyBenefits());
        dto.setCoverageDetails(policy.getCoverageDetails());
        dto.setExclusions(policy.getExclusions());
        dto.setTermsConditions(policy.getTermsConditions());
        dto.setStatus(policy.getStatus());
        dto.setCreatedAt(policy.getCreatedAt());

        if (policy.getProvider() != null) {
            dto.setProviderName(policy.getProvider().getCompanyName());
        }
        return dto;
    }

    public List<PolicyResponseDTO> toResponseDTOList(List<Policy> policies) {
        if (policies == null || policies.isEmpty()) {
            return Collections.emptyList();
        }
        return policies.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    public PolicyComparisonResponseDTO toComparisonResponseDTO(List<Policy> policies) {
        PolicyComparisonResponseDTO comparisonDTO = new PolicyComparisonResponseDTO();
        List<PolicyResponseDTO> policyDTOs = toResponseDTOList(policies);
        comparisonDTO.setPolicies(policyDTOs);

        policyDTOs.stream()
                .min(Comparator.comparing(PolicyResponseDTO::getPremiumAmount))
                .ifPresent(p -> comparisonDTO.setLowestPremiumPolicyId(p.getPolicyId()));

        policyDTOs.stream()
                .max(Comparator.comparing(PolicyResponseDTO::getCoverageAmount))
                .ifPresent(p -> comparisonDTO.setHighestCoveragePolicyId(p.getPolicyId()));

        return comparisonDTO;
    }
}
