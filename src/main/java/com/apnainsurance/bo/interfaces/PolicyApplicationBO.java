package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.PolicyApplication;
import com.apnainsurance.enums.ApplicationStatus;
import java.util.List;
public interface PolicyApplicationBO {
    PolicyApplication applyForPolicy(Integer customerUserId, Integer policyId, String remarks);
    PolicyApplication getApplicationById(Integer applicationId);
    List<PolicyApplication> getApplicationsByCustomerId(Integer customerId);
    List<PolicyApplication> getApplicationsByProviderId(Integer providerId);
    PolicyApplication updateApplicationStatus(Integer applicationId, Integer providerUserId, ApplicationStatus status, String remarks);
}
