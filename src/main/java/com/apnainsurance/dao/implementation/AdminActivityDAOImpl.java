package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.AdminActivityDAO;
import com.apnainsurance.entity.AdminActivity;
import com.apnainsurance.entity.User;
import com.apnainsurance.entity.view.DashboardStatistics;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class AdminActivityDAOImpl implements AdminActivityDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_JOIN_SELECT = """
            SELECT aa.activity_id, aa.admin_user_id, aa.activity_description, aa.activity_time,
                   u.email AS admin_email
            FROM admin_activity aa
            JOIN users u ON aa.admin_user_id = u.user_id
            """;

    private final RowMapper<AdminActivity> activityRowMapper = (rs, rowNum) -> {
        AdminActivity activity = new AdminActivity();
        activity.setActivityId(rs.getInt("activity_id"));
        activity.setAdminUserId(rs.getInt("admin_user_id"));
        activity.setActivityDescription(rs.getString("activity_description"));
        Timestamp activityTime = rs.getTimestamp("activity_time");
        if (activityTime != null) {
            activity.setActivityTime(activityTime.toLocalDateTime());
        }

        User adminUser = new User();
        adminUser.setUserId(rs.getInt("admin_user_id"));
        adminUser.setEmail(rs.getString("admin_email"));
        activity.setAdminUser(adminUser);

        return activity;
    };

    private final RowMapper<DashboardStatistics> statsRowMapper = (rs, rowNum) -> {
        DashboardStatistics stats = new DashboardStatistics();
        stats.setTotalCustomers(rs.getLong("total_customers"));
        stats.setTotalProviders(rs.getLong("total_providers"));
        stats.setTotalPolicies(rs.getLong("total_policies"));
        stats.setActivePolicies(rs.getLong("active_policies"));
        stats.setTotalClaims(rs.getLong("total_claims"));
        stats.setPurchasedPolicies(rs.getLong("purchased_policies"));
        return stats;
    };

    public AdminActivityDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public AdminActivity save(AdminActivity activity) {
        String sql = "INSERT INTO admin_activity (admin_user_id, activity_description) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"activity_id"});
            ps.setInt(1, activity.getAdminUserId());
            ps.setString(2, activity.getActivityDescription());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            activity.setActivityId(keyHolder.getKey().intValue());
        }
        return findById(activity.getActivityId()).orElse(activity);
    }

    @Override
    public Optional<AdminActivity> findById(Integer activityId) {
        String sql = BASE_JOIN_SELECT + " WHERE aa.activity_id = ?";
        List<AdminActivity> results = jdbcTemplate.query(sql, activityRowMapper, activityId);
        return results.stream().findFirst();
    }

    @Override
    public List<AdminActivity> findAll() {
        String sql = BASE_JOIN_SELECT + " ORDER BY aa.activity_time DESC, aa.activity_id DESC";
        return jdbcTemplate.query(sql, activityRowMapper);
    }

    @Override
    public boolean update(AdminActivity activity) {
        String sql = "UPDATE admin_activity SET activity_description = ? WHERE activity_id = ?";
        return jdbcTemplate.update(sql, activity.getActivityDescription(), activity.getActivityId()) > 0;
    }

    @Override
    public boolean deleteById(Integer activityId) {
        String sql = "DELETE FROM admin_activity WHERE activity_id = ?";
        return jdbcTemplate.update(sql, activityId) > 0;
    }

    @Override
    public List<AdminActivity> findByAdminUserId(Integer adminUserId) {
        String sql = BASE_JOIN_SELECT + " WHERE aa.admin_user_id = ? ORDER BY aa.activity_time DESC";
        return jdbcTemplate.query(sql, activityRowMapper, adminUserId);
    }

    @Override
    public DashboardStatistics getDashboardStatistics() {
        String sql = """
                SELECT total_customers, total_providers, total_policies,
                       active_policies, total_claims, purchased_policies
                FROM dashboard_statistics
                """;
        List<DashboardStatistics> results = jdbcTemplate.query(sql, statsRowMapper);
        return results.stream().findFirst().orElseGet(DashboardStatistics::new);
    }
}
