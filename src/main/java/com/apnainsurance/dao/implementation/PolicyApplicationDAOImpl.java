package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.PolicyApplicationDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.PolicyApplication;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.ApplicationStatus;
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
public class PolicyApplicationDAOImpl implements PolicyApplicationDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_JOIN_SELECT = """
            SELECT pa.application_id, pa.customer_id, pa.policy_id, pa.application_date,
                   pa.status, pa.remarks,
                   c.first_name, c.last_name, c.mobile,
                   p.product_code, p.policy_name, p.coverage_amount, p.premium_amount, p.duration_months,
                   pr.provider_id, pr.company_name
            FROM policy_applications pa
            JOIN customers c ON pa.customer_id = c.customer_id
            JOIN policies p ON pa.policy_id = p.policy_id
            JOIN providers pr ON p.provider_id = pr.provider_id
            """;

    private final RowMapper<PolicyApplication> applicationRowMapper = (rs, rowNum) -> {
        PolicyApplication app = new PolicyApplication();
        app.setApplicationId(rs.getInt("application_id"));
        app.setCustomerId(rs.getInt("customer_id"));
        app.setPolicyId(rs.getInt("policy_id"));

        Timestamp appDate = rs.getTimestamp("application_date");
        if (appDate != null) {
            app.setApplicationDate(appDate.toLocalDateTime());
        }
        app.setStatus(ApplicationStatus.valueOf(rs.getString("status")));
        app.setRemarks(rs.getString("remarks"));

        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setFirstName(rs.getString("first_name"));
        customer.setLastName(rs.getString("last_name"));
        customer.setMobile(rs.getString("mobile"));
        app.setCustomer(customer);

        Provider provider = new Provider();
        provider.setProviderId(rs.getInt("provider_id"));
        provider.setCompanyName(rs.getString("company_name"));

        Policy policy = new Policy();
        policy.setPolicyId(rs.getInt("policy_id"));
        policy.setProviderId(rs.getInt("provider_id"));
        policy.setProductCode(rs.getString("product_code"));
        policy.setPolicyName(rs.getString("policy_name"));
        policy.setCoverageAmount(rs.getBigDecimal("coverage_amount"));
        policy.setPremiumAmount(rs.getBigDecimal("premium_amount"));
        policy.setDurationMonths(rs.getInt("duration_months"));
        policy.setProvider(provider);
        app.setPolicy(policy);

        return app;
    };

    public PolicyApplicationDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public PolicyApplication save(PolicyApplication application) {
        String sql = """
                INSERT INTO policy_applications (customer_id, policy_id, status, remarks)
                VALUES (?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"application_id"});
            ps.setInt(1, application.getCustomerId());
            ps.setInt(2, application.getPolicyId());
            ps.setString(3, (application.getStatus() != null
                    ? application.getStatus() : ApplicationStatus.SUBMITTED).name());
            ps.setString(4, application.getRemarks());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            application.setApplicationId(keyHolder.getKey().intValue());
        }
        return findById(application.getApplicationId()).orElse(application);
    }

    @Override
    public Optional<PolicyApplication> findById(Integer applicationId) {
        String sql = BASE_JOIN_SELECT + " WHERE pa.application_id = ?";
        List<PolicyApplication> results = jdbcTemplate.query(sql, applicationRowMapper, applicationId);
        return results.stream().findFirst();
    }

    @Override
    public List<PolicyApplication> findAll() {
        String sql = BASE_JOIN_SELECT + " ORDER BY pa.application_date DESC";
        return jdbcTemplate.query(sql, applicationRowMapper);
    }

    @Override
    public boolean update(PolicyApplication application) {
        String sql = "UPDATE policy_applications SET status = ?, remarks = ? WHERE application_id = ?";
        return jdbcTemplate.update(sql,
                application.getStatus().name(),
                application.getRemarks(),
                application.getApplicationId()) > 0;
    }

    @Override
    public boolean deleteById(Integer applicationId) {
        String sql = "DELETE FROM policy_applications WHERE application_id = ?";
        return jdbcTemplate.update(sql, applicationId) > 0;
    }

    @Override
    public List<PolicyApplication> findByCustomerId(Integer customerId) {
        String sql = BASE_JOIN_SELECT + " WHERE pa.customer_id = ? ORDER BY pa.application_date DESC";
        return jdbcTemplate.query(sql, applicationRowMapper, customerId);
    }

    @Override
    public List<PolicyApplication> findByPolicyId(Integer policyId) {
        String sql = BASE_JOIN_SELECT + " WHERE pa.policy_id = ? ORDER BY pa.application_date DESC";
        return jdbcTemplate.query(sql, applicationRowMapper, policyId);
    }

    @Override
    public List<PolicyApplication> findByProviderId(Integer providerId) {
        String sql = BASE_JOIN_SELECT + " WHERE p.provider_id = ? ORDER BY pa.application_date DESC";
        return jdbcTemplate.query(sql, applicationRowMapper, providerId);
    }

    @Override
    public boolean updateStatus(Integer applicationId, ApplicationStatus status, String remarks) {
        String sql = "UPDATE policy_applications SET status = ?, remarks = ? WHERE application_id = ?";
        return jdbcTemplate.update(sql, status.name(), remarks, applicationId) > 0;
    }
}
