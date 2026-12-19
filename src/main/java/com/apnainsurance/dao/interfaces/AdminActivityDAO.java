package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.AdminActivity;
import com.apnainsurance.entity.view.DashboardStatistics;
import java.util.List;

public interface AdminActivityDAO extends BaseDAO<AdminActivity, Integer> {
    List<AdminActivity> findByAdminUserId(Integer adminUserId);
    DashboardStatistics getDashboardStatistics();
}
