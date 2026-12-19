package com.apnainsurance.dto.response;

import com.apnainsurance.enums.ApprovalStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProviderResponseDTO {

    private Integer providerId;
    private Integer userId;
    private String email;
    private String companyName;
    private String registrationNo;
    private String gstNo;
    private String contactNumber;
    private String companyAddress;
    private String websiteUrl;
    private ApprovalStatus approvalStatus;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private List<DocumentResponseDTO> licenseDocuments = new ArrayList<>();

    public ProviderResponseDTO() {
    }

    public Integer getProviderId() { return providerId; }
    public void setProviderId(Integer providerId) { this.providerId = providerId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }
    public String getGstNo() { return gstNo; }
    public void setGstNo(String gstNo) { this.gstNo = gstNo; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getCompanyAddress() { return companyAddress; }
    public void setCompanyAddress(String companyAddress) { this.companyAddress = companyAddress; }
    public String getWebsiteUrl() { return websiteUrl; }
    public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }
    public ApprovalStatus getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(ApprovalStatus approvalStatus) { this.approvalStatus = approvalStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<DocumentResponseDTO> getLicenseDocuments() { return licenseDocuments; }
    public void setLicenseDocuments(List<DocumentResponseDTO> licenseDocuments) {
        this.licenseDocuments = licenseDocuments != null ? licenseDocuments : new ArrayList<>();
    }
}
