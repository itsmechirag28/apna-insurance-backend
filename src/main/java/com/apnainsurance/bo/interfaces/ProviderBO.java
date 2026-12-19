package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.ApprovalStatus;
import java.util.List;
public interface ProviderBO {
    Provider registerProvider(String email, String rawPassword, String companyName, String registrationNo, String gstNo, String contactNumber, String companyAddress, String websiteUrl);
    Provider getProviderById(Integer providerId);
    Provider getProviderByUserId(Integer userId);
    List<Provider> getAllProviders();
    List<Provider> getProvidersByApprovalStatus(ApprovalStatus status);
    Provider updateProviderProfile(Integer providerId, Integer requestingUserId, String companyName, String contactNumber, String companyAddress, String websiteUrl);
    Provider reviewProviderRegistration(Integer providerId, Integer adminUserId, ApprovalStatus decision, String rejectionReason);
}
