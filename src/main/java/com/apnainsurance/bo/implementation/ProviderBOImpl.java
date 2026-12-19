package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.bo.interfaces.ProviderBO;
import com.apnainsurance.dao.interfaces.AdminActivityDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.AdminActivity;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.ApprovalStatus;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.DuplicateResourceException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import com.apnainsurance.util.PasswordUtil;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProviderBOImpl implements ProviderBO {

    private final UserDAO userDAO;
    private final ProviderDAO providerDAO;
    private final AdminActivityDAO adminActivityDAO;
    private final NotificationBO notificationBO;
    private final PasswordUtil passwordUtil;

    public ProviderBOImpl(UserDAO userDAO, ProviderDAO providerDAO,
                          AdminActivityDAO adminActivityDAO, NotificationBO notificationBO,
                          PasswordUtil passwordUtil) {
        this.userDAO = userDAO;
        this.providerDAO = providerDAO;
        this.adminActivityDAO = adminActivityDAO;
        this.notificationBO = notificationBO;
        this.passwordUtil = passwordUtil;
    }

    @Override
    @Transactional
    public Provider registerProvider(String email, String rawPassword, String companyName,
                                     String registrationNo, String gstNo, String contactNumber,
                                     String companyAddress, String websiteUrl) {
        if (email == null || email.isBlank()) {
            throw new BusinessValidationException("Email address is required");
        }
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new BusinessValidationException("Password must be at least 8 characters long");
        }
        if (companyName == null || companyName.isBlank()
                || registrationNo == null || registrationNo.isBlank()
                || gstNo == null || gstNo.isBlank()
                || companyAddress == null || companyAddress.isBlank()) {
            throw new BusinessValidationException("Company name, registration number, GST number, and address are required");
        }
        if (contactNumber == null || !contactNumber.matches("^[0-9]{10,15}$")) {
            throw new BusinessValidationException("Contact number must be 10 to 15 digits");
        }

        String normalizedEmail = email.trim().toLowerCase();
        if (userDAO.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Email already registered: " + normalizedEmail);
        }
        if (providerDAO.existsByRegistrationNo(registrationNo.trim())) {
            throw new DuplicateResourceException("Provider registration number already exists: " + registrationNo);
        }
        if (providerDAO.existsByGstNo(gstNo.trim())) {
            throw new DuplicateResourceException("Provider GST number already exists: " + gstNo);
        }

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordUtil.hashPassword(rawPassword));
        user.setRole(UserRole.PROVIDER);
        user.setStatus(UserStatus.PENDING);
        User savedUser = userDAO.save(user);

        Provider provider = new Provider();
        provider.setUserId(savedUser.getUserId());
        provider.setCompanyName(companyName.trim());
        provider.setRegistrationNo(registrationNo.trim().toUpperCase());
        provider.setGstNo(gstNo.trim().toUpperCase());
        provider.setContactNumber(contactNumber.trim());
        provider.setCompanyAddress(companyAddress.trim());
        provider.setWebsiteUrl(websiteUrl);
        provider.setApprovalStatus(ApprovalStatus.PENDING);

        Provider savedProvider = providerDAO.save(provider);
        savedProvider.setUser(savedUser);

        notificationBO.notifyAllAdmins(
                "New Insurance Provider Registration",
                "Provider '" + savedProvider.getCompanyName() + "' (Reg No: "
                        + savedProvider.getRegistrationNo() + ") registered and awaits license verification."
        );

        return savedProvider;
    }

    @Override
    public Provider getProviderById(Integer providerId) {
        return providerDAO.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "providerId", providerId));
    }

    @Override
    public Provider getProviderByUserId(Integer userId) {
        return providerDAO.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "userId", userId));
    }

    @Override
    public List<Provider> getAllProviders() {
        return providerDAO.findAll();
    }

    @Override
    public List<Provider> getProvidersByApprovalStatus(ApprovalStatus status) {
        return providerDAO.findByApprovalStatus(status);
    }

    @Override
    @Transactional
    public Provider updateProviderProfile(Integer providerId, Integer requestingUserId,
                                          String companyName, String contactNumber,
                                          String companyAddress, String websiteUrl) {
        Provider existing = getProviderById(providerId);
        if (!existing.getUserId().equals(requestingUserId)) {
            throw new UnauthorizedActionException("You are not authorized to update another provider's profile");
        }
        if (companyName == null || companyName.isBlank() || companyAddress == null || companyAddress.isBlank()) {
            throw new BusinessValidationException("Company name and address are required");
        }
        if (contactNumber == null || !contactNumber.matches("^[0-9]{10,15}$")) {
            throw new BusinessValidationException("Contact number must be 10 to 15 digits");
        }

        existing.setCompanyName(companyName.trim());
        existing.setContactNumber(contactNumber.trim());
        existing.setCompanyAddress(companyAddress.trim());
        existing.setWebsiteUrl(websiteUrl);

        providerDAO.update(existing);
        return getProviderById(providerId);
    }

    @Override
    @Transactional
    public Provider reviewProviderRegistration(Integer providerId, Integer adminUserId,
                                               ApprovalStatus decision, String rejectionReason) {
        User admin = userDAO.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin User", "userId", adminUserId));
        if (admin.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedActionException("Only Admin users can approve or reject provider registrations");
        }
        if (decision == null || decision == ApprovalStatus.PENDING) {
            throw new BusinessValidationException("Approval decision must be APPROVED or REJECTED");
        }

        Provider provider = getProviderById(providerId);
        if (decision == ApprovalStatus.REJECTED && (rejectionReason == null || rejectionReason.isBlank())) {
            throw new BusinessValidationException("Rejection reason is mandatory when rejecting a provider");
        }

        String cleanReason = (decision == ApprovalStatus.REJECTED) ? rejectionReason.trim() : null;
        providerDAO.updateApprovalStatus(providerId, decision, cleanReason);

        UserStatus newUserStatus = (decision == ApprovalStatus.APPROVED)
                ? UserStatus.ACTIVE : UserStatus.INACTIVE;
        userDAO.updateStatus(provider.getUserId(), newUserStatus);

        AdminActivity activity = new AdminActivity();
        activity.setAdminUserId(adminUserId);
        activity.setActivityDescription("Provider '" + provider.getCompanyName()
                + "' (ID: " + providerId + ") marked as " + decision.name());
        adminActivityDAO.save(activity);

        String msg = (decision == ApprovalStatus.APPROVED)
                ? "Congratulations! Your provider registration for '" + provider.getCompanyName()
                + "' has been approved. You can now publish Life Insurance policies."
                : "Your provider registration for '" + provider.getCompanyName()
                + "' was rejected. Reason: " + cleanReason;
        notificationBO.sendNotification(provider.getUserId(), "Provider Registration " + decision.name(), msg);

        return getProviderById(providerId);
    }
}
