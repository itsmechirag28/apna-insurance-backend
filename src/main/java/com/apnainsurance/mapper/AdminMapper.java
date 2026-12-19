package com.apnainsurance.mapper;

import com.apnainsurance.dto.response.AdminActivityDTO;
import com.apnainsurance.dto.response.DashboardStatisticsDTO;
import com.apnainsurance.entity.AdminActivity;
import com.apnainsurance.entity.view.DashboardStatistics;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class AdminMapper {

    public DashboardStatisticsDTO toStatisticsDTO(DashboardStatistics stats) {
        if (stats == null) {
            return new DashboardStatisticsDTO();
        }
        DashboardStatisticsDTO dto = new DashboardStatisticsDTO();
        dto.setTotalCustomers(stats.getTotalCustomers());
        dto.setTotalProviders(stats.getTotalProviders());
        dto.setTotalPolicies(stats.getTotalPolicies());
        dto.setActivePolicies(stats.getActivePolicies());
        dto.setTotalClaims(stats.getTotalClaims());
        dto.setPurchasedPolicies(stats.getPurchasedPolicies());
        return dto;
    }

    public AdminActivityDTO toActivityDTO(AdminActivity activity) {
        if (activity == null) {
            return null;
        }
        AdminActivityDTO dto = new AdminActivityDTO();
        dto.setActivityId(activity.getActivityId());
        dto.setAdminUserId(activity.getAdminUserId());
        dto.setActivityDescription(activity.getActivityDescription());
        dto.setActivityTime(activity.getActivityTime());
        if (activity.getAdminUser() != null) {
            dto.setAdminEmail(activity.getAdminUser().getEmail());
        }
        return dto;
    }

    public List<AdminActivityDTO> toActivityDTOList(List<AdminActivity> activities) {
        if (activities == null || activities.isEmpty()) {
            return Collections.emptyList();
        }
        return activities.stream().map(this::toActivityDTO).collect(Collectors.toList());
    }
}
