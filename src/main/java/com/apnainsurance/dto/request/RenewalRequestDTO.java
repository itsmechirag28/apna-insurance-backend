package com.apnainsurance.dto.request;

import jakarta.validation.constraints.NotNull;

public class RenewalRequestDTO {

    @NotNull(message = "Customer policy ID is required")
    private Integer customerPolicyId;

    private String remarks;

    public RenewalRequestDTO() {
    }

    public Integer getCustomerPolicyId() { return customerPolicyId; }
    public void setCustomerPolicyId(Integer customerPolicyId) { this.customerPolicyId = customerPolicyId; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
