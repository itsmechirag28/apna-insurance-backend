package com.apnainsurance.dto.response;

import com.apnainsurance.enums.ApplicationStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PolicyApplicationResponseDTO {

    private Integer applicationId;
    private Integer customerId;
    private String customerName;
    private Integer policyId;
    private String productCode;
    private String policyName;
    private String providerName;
    private LocalDateTime applicationDate;
    private ApplicationStatus status;
    private String remarks;
    private List<DocumentResponseDTO> documents = new ArrayList<>();

    public PolicyApplicationResponseDTO() {
    }

    public Integer getApplicationId() { return applicationId; }
    public void setApplicationId(Integer applicationId) { this.applicationId = applicationId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public Integer getPolicyId() { return policyId; }
    public void setPolicyId(Integer policyId) { this.policyId = policyId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public LocalDateTime getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDateTime applicationDate) { this.applicationDate = applicationDate; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public List<DocumentResponseDTO> getDocuments() { return documents; }
    public void setDocuments(List<DocumentResponseDTO> documents) {
        this.documents = documents != null ? documents : new ArrayList<>();
    }
}
