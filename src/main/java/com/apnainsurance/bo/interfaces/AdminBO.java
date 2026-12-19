package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.AdminActivity;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.view.DashboardStatistics;
import java.util.List;
public interface AdminBO {
    DashboardStatistics getDashboardStatistics();
    List<CustomerPolicy> getAllPurchasedPolicies();
    List<AdminActivity> getAllAdminActivities();
}
