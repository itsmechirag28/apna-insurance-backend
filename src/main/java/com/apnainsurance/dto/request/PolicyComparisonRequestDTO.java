package com.apnainsurance.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public class PolicyComparisonRequestDTO {

    @NotEmpty(message = "Policy IDs list cannot be empty")
    @Size(min = 2, max = 4, message = "You must select between 2 and 4 policies to compare")
    private List<Integer> policyIds;

    public PolicyComparisonRequestDTO() {
    }

    public PolicyComparisonRequestDTO(List<Integer> policyIds) {
        this.policyIds = policyIds;
    }

    public List<Integer> getPolicyIds() { return policyIds; }
    public void setPolicyIds(List<Integer> policyIds) { this.policyIds = policyIds; }
}
