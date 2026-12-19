package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.CustomerBO;
import com.apnainsurance.bo.interfaces.ProviderBO;
import com.apnainsurance.bo.interfaces.UserBO;
import com.apnainsurance.dto.request.CustomerRegistrationRequestDTO;
import com.apnainsurance.dto.request.LoginRequestDTO;
import com.apnainsurance.dto.request.ProviderRegistrationRequestDTO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.CustomerResponseDTO;
import com.apnainsurance.dto.response.LoginResponseDTO;
import com.apnainsurance.dto.response.ProviderResponseDTO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.mapper.CustomerMapper;
import com.apnainsurance.mapper.ProviderMapper;
import com.apnainsurance.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserBO userBO;
    private final CustomerBO customerBO;
    private final ProviderBO providerBO;
    private final CustomerMapper customerMapper;
    private final ProviderMapper providerMapper;
    private final JwtUtil jwtUtil;

    public AuthController(UserBO userBO, CustomerBO customerBO, ProviderBO providerBO,
                          CustomerMapper customerMapper, ProviderMapper providerMapper, JwtUtil jwtUtil) {
        this.userBO = userBO;
        this.customerBO = customerBO;
        this.providerBO = providerBO;
        this.customerMapper = customerMapper;
        this.providerMapper = providerMapper;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register/customer")
    public ResponseEntity<ApiResponseDTO<CustomerResponseDTO>> registerCustomer(
            @Valid @RequestBody CustomerRegistrationRequestDTO req) {
        Customer saved = customerBO.registerCustomer(req.getEmail(), req.getPassword(),
                req.getFirstName(), req.getLastName(), req.getMobile(),
                req.getDob(), req.getGender(), req.getAddress());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok("Customer registered successfully", customerMapper.toResponseDTO(saved)));
    }

    @PostMapping("/register/provider")
    public ResponseEntity<ApiResponseDTO<ProviderResponseDTO>> registerProvider(
            @Valid @RequestBody ProviderRegistrationRequestDTO req) {
        Provider saved = providerBO.registerProvider(req.getEmail(), req.getPassword(),
                req.getCompanyName(), req.getRegistrationNo(), req.getGstNo(),
                req.getContactNumber(), req.getCompanyAddress(), req.getWebsiteUrl());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok("Provider registered. Pending Admin approval.", providerMapper.toResponseDTO(saved)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDTO<LoginResponseDTO>> login(@Valid @RequestBody LoginRequestDTO req) {
        User user = userBO.authenticateUser(req.getEmail(), req.getPassword());
        String token = jwtUtil.generateToken(user);
        Integer profileId = null;
        if (user.getRole() == UserRole.CUSTOMER) {
            profileId = customerBO.getCustomerByUserId(user.getUserId()).getCustomerId();
        } else if (user.getRole() == UserRole.PROVIDER) {
            profileId = providerBO.getProviderByUserId(user.getUserId()).getProviderId();
        }
        LoginResponseDTO body = new LoginResponseDTO(token, user.getUserId(), profileId,
                user.getEmail(), user.getRole(), user.getStatus());
        return ResponseEntity.ok(ApiResponseDTO.ok("Login successful", body));
    }
}
