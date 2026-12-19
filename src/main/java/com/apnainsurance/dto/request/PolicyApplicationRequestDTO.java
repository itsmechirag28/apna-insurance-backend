package com.apnainsurance.dto.request;

import jakarta.validation.constraints.NotNull;

public class PolicyApplicationRequestDTO {

    @NotNull(message = "Policy ID is required")
    private Integer policyId;

    private String remarks;

    public PolicyApplicationRequestDTO() {
    }

    public Integer getPolicyId() { return policyId; }
    public void setPolicyId(Integer policyId) { this.policyId = policyId; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
