package com.apnainsurance.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ProviderRegistrationRequestDTO {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
    private String password;

    @NotBlank(message = "Company name is required")
    @Size(max = 150, message = "Company name cannot exceed 150 characters")
    private String companyName;

    @NotBlank(message = "IRDAI registration number is required")
    @Size(max = 50, message = "Registration number cannot exceed 50 characters")
    private String registrationNo;

    @NotBlank(message = "GST number is required")
    @Size(max = 20, message = "GST number cannot exceed 20 characters")
    private String gstNo;

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Contact number must be 10 to 15 digits")
    private String contactNumber;

    @NotBlank(message = "Company address is required")
    private String companyAddress;

    @Size(max = 255, message = "Website URL cannot exceed 255 characters")
    private String websiteUrl;

    public ProviderRegistrationRequestDTO() {
    }

    public ProviderRegistrationRequestDTO(String email, String password, String companyName,
                                          String registrationNo, String gstNo, String contactNumber,
                                          String companyAddress, String websiteUrl) {
        this.email = email;
        this.password = password;
        this.companyName = companyName;
        this.registrationNo = registrationNo;
        this.gstNo = gstNo;
        this.contactNumber = contactNumber;
        this.companyAddress = companyAddress;
        this.websiteUrl = websiteUrl;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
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
}
