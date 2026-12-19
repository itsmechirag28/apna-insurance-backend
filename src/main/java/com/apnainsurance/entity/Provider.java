package com.apnainsurance.entity;

import com.apnainsurance.enums.ApprovalStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Provider {

    private Integer providerId;
    private Integer userId;
    private String companyName;
    private String registrationNo;
    private String gstNo;
    private String contactNumber;
    private String companyAddress;
    private String websiteUrl;
    private ApprovalStatus approvalStatus;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private User user;
    private List<Document> licenseDocuments = new ArrayList<>();

    public Provider() {
    }

    public Provider(Integer providerId, Integer userId, String companyName, String registrationNo,
                    String gstNo, String contactNumber, String companyAddress, String websiteUrl,
                    ApprovalStatus approvalStatus, String rejectionReason, LocalDateTime createdAt) {
        this.providerId = providerId;
        this.userId = userId;
        this.companyName = companyName;
        this.registrationNo = registrationNo;
        this.gstNo = gstNo;
        this.contactNumber = contactNumber;
        this.companyAddress = companyAddress;
        this.websiteUrl = websiteUrl;
        this.approvalStatus = approvalStatus;
        this.rejectionReason = rejectionReason;
        this.createdAt = createdAt;
    }

    public Integer getProviderId() { return providerId; }
    public void setProviderId(Integer providerId) { this.providerId = providerId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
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
    public User getUser() { return user; }
    public void setUser(User user) {
        this.user = user;
        if (user != null && user.getUserId() != null) {
            this.userId = user.getUserId();
        }
    }
    public List<Document> getLicenseDocuments() { return licenseDocuments; }
    public void setLicenseDocuments(List<Document> licenseDocuments) {
        this.licenseDocuments = licenseDocuments != null ? licenseDocuments : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Provider provider)) return false;
        return Objects.equals(providerId, provider.providerId) && Objects.equals(registrationNo, provider.registrationNo);
    }

    @Override
    public int hashCode() { return Objects.hash(providerId, registrationNo); }

    @Override
    public String toString() {
        return "Provider{providerId=" + providerId + ", userId=" + userId + ", companyName='" + companyName + "', registrationNo='" + registrationNo + "', approvalStatus=" + approvalStatus + '}';
    }
}
