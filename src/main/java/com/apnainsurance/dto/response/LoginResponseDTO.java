package com.apnainsurance.dto.response;

import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;

public class LoginResponseDTO {

    private String token;
    private String tokenType;
    private Integer userId;
    private Integer profileId;
    private String email;
    private UserRole role;
    private UserStatus status;

    public LoginResponseDTO() {
        this.tokenType = "Bearer";
    }

    public LoginResponseDTO(String token, Integer userId, Integer profileId,
                            String email, UserRole role, UserStatus status) {
        this.token = token;
        this.tokenType = "Bearer";
        this.userId = userId;
        this.profileId = profileId;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getProfileId() { return profileId; }
    public void setProfileId(Integer profileId) { this.profileId = profileId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }
}
