package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.AdminBO;
import com.apnainsurance.dto.response.AdminActivityDTO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.CustomerPolicyResponseDTO;
import com.apnainsurance.dto.response.DashboardStatisticsDTO;
import com.apnainsurance.mapper.AdminMapper;
import com.apnainsurance.mapper.CustomerPolicyMapper;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminBO adminBO;
    private final AdminMapper adminMapper;
    private final CustomerPolicyMapper customerPolicyMapper;

    public AdminController(AdminBO adminBO, AdminMapper adminMapper, CustomerPolicyMapper customerPolicyMapper) {
        this.adminBO = adminBO;
        this.adminMapper = adminMapper;
        this.customerPolicyMapper = customerPolicyMapper;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponseDTO<DashboardStatisticsDTO>> dashboard() {
        return ResponseEntity.ok(ApiResponseDTO.ok("Dashboard statistics fetched",
                adminMapper.toStatisticsDTO(adminBO.getDashboardStatistics())));
    }

    @GetMapping("/purchased-policies")
    public ResponseEntity<ApiResponseDTO<List<CustomerPolicyResponseDTO>>> purchasedPolicies() {
        return ResponseEntity.ok(ApiResponseDTO.ok("Purchased policies fetched",
                customerPolicyMapper.toResponseDTOList(adminBO.getAllPurchasedPolicies())));
    }

    @GetMapping("/activities")
    public ResponseEntity<ApiResponseDTO<List<AdminActivityDTO>>> activities() {
        return ResponseEntity.ok(ApiResponseDTO.ok("Admin activities fetched",
                adminMapper.toActivityDTOList(adminBO.getAllAdminActivities())));
    }
}
