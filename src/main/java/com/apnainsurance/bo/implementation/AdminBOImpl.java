package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.AdminBO;
import com.apnainsurance.dao.interfaces.AdminActivityDAO;
import com.apnainsurance.dao.interfaces.CustomerPolicyDAO;
import com.apnainsurance.entity.AdminActivity;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.view.DashboardStatistics;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AdminBOImpl implements AdminBO {

    private final AdminActivityDAO adminActivityDAO;
    private final CustomerPolicyDAO customerPolicyDAO;

    public AdminBOImpl(AdminActivityDAO adminActivityDAO, CustomerPolicyDAO customerPolicyDAO) {
        this.adminActivityDAO = adminActivityDAO;
        this.customerPolicyDAO = customerPolicyDAO;
    }

    @Override
    public DashboardStatistics getDashboardStatistics() {
        return adminActivityDAO.getDashboardStatistics();
    }

    @Override
    public List<CustomerPolicy> getAllPurchasedPolicies() {
        return customerPolicyDAO.findAll();
    }

    @Override
    public List<AdminActivity> getAllAdminActivities() {
        return adminActivityDAO.findAll();
    }
}
