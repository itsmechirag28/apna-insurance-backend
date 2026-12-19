package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.RenewalDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Renewal;
import com.apnainsurance.entity.view.DueRenewalView;
import com.apnainsurance.enums.RenewalStatus;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class RenewalDAOImpl implements RenewalDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_JOIN_SELECT = """
            SELECT r.renewal_id, r.customer_policy_id, r.renewal_premium, r.renewal_date, r.status, r.remarks,
                   cp.policy_number, cp.customer_id, cp.policy_id, cp.expiry_date,
                   c.user_id AS customer_user_id, c.first_name, c.last_name,
                   p.policy_name, p.provider_id, p.duration_months
            FROM renewals r
            JOIN customer_policies cp ON r.customer_policy_id = cp.customer_policy_id
            JOIN customers c ON cp.customer_id = c.customer_id
            JOIN policies p ON cp.policy_id = p.policy_id
            """;

    private final RowMapper<Renewal> renewalRowMapper = (rs, rowNum) -> {
        Renewal renewal = new Renewal();
        renewal.setRenewalId(rs.getInt("renewal_id"));
        renewal.setCustomerPolicyId(rs.getInt("customer_policy_id"));
        renewal.setRenewalPremium(rs.getBigDecimal("renewal_premium"));

        Date renewalDate = rs.getDate("renewal_date");
        if (renewalDate != null) {
            renewal.setRenewalDate(renewalDate.toLocalDate());
        }
        renewal.setStatus(RenewalStatus.valueOf(rs.getString("status")));
        renewal.setRemarks(rs.getString("remarks"));

        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setUserId(rs.getInt("customer_user_id"));
        customer.setFirstName(rs.getString("first_name"));
        customer.setLastName(rs.getString("last_name"));

        Policy policy = new Policy();
        policy.setPolicyId(rs.getInt("policy_id"));
        policy.setProviderId(rs.getInt("provider_id"));
        policy.setPolicyName(rs.getString("policy_name"));
        policy.setDurationMonths(rs.getInt("duration_months"));

        CustomerPolicy cp = new CustomerPolicy();
        cp.setCustomerPolicyId(rs.getInt("customer_policy_id"));
        cp.setCustomerId(rs.getInt("customer_id"));
        cp.setPolicyId(rs.getInt("policy_id"));
        cp.setPolicyNumber(rs.getString("policy_number"));
        Date expiryDate = rs.getDate("expiry_date");
        if (expiryDate != null) {
            cp.setExpiryDate(expiryDate.toLocalDate());
        }
        cp.setCustomer(customer);
        cp.setPolicy(policy);
        renewal.setCustomerPolicy(cp);

        return renewal;
    };

    private final RowMapper<DueRenewalView> dueRenewalRowMapper = (rs, rowNum) -> {
        DueRenewalView view = new DueRenewalView();
        view.setCustomerPolicyId(rs.getInt("customer_policy_id"));
        view.setPolicyNumber(rs.getString("policy_number"));
        view.setCustomerId(rs.getInt("customer_id"));
        view.setCustomerName(rs.getString("customer_name"));
        view.setPolicyName(rs.getString("policy_name"));
        Date expiryDate = rs.getDate("expiry_date");
        if (expiryDate != null) {
            view.setExpiryDate(expiryDate.toLocalDate());
        }
        return view;
    };

    public RenewalDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Renewal save(Renewal renewal) {
        String sql = """
                INSERT INTO renewals (customer_policy_id, renewal_premium, renewal_date, status, remarks)
                VALUES (?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"renewal_id"});
            ps.setInt(1, renewal.getCustomerPolicyId());
            ps.setBigDecimal(2, renewal.getRenewalPremium());
            ps.setDate(3, Date.valueOf(renewal.getRenewalDate()));
            ps.setString(4, (renewal.getStatus() != null
                    ? renewal.getStatus() : RenewalStatus.PENDING).name());
            ps.setString(5, renewal.getRemarks());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            renewal.setRenewalId(keyHolder.getKey().intValue());
        }
        return findById(renewal.getRenewalId()).orElse(renewal);
    }

    @Override
    public Optional<Renewal> findById(Integer renewalId) {
        String sql = BASE_JOIN_SELECT + " WHERE r.renewal_id = ?";
        List<Renewal> results = jdbcTemplate.query(sql, renewalRowMapper, renewalId);
        return results.stream().findFirst();
    }

    @Override
    public List<Renewal> findAll() {
        String sql = BASE_JOIN_SELECT + " ORDER BY r.renewal_date DESC, r.renewal_id DESC";
        return jdbcTemplate.query(sql, renewalRowMapper);
    }

    @Override
    public boolean update(Renewal renewal) {
        String sql = """
                UPDATE renewals
                SET renewal_premium = ?, renewal_date = ?, status = ?, remarks = ?
                WHERE renewal_id = ?
                """;
        return jdbcTemplate.update(sql,
                renewal.getRenewalPremium(),
                Date.valueOf(renewal.getRenewalDate()),
                renewal.getStatus().name(),
                renewal.getRemarks(),
                renewal.getRenewalId()) > 0;
    }

    @Override
    public boolean deleteById(Integer renewalId) {
        String sql = "DELETE FROM renewals WHERE renewal_id = ?";
        return jdbcTemplate.update(sql, renewalId) > 0;
    }

    @Override
    public List<Renewal> findByCustomerPolicyId(Integer customerPolicyId) {
        String sql = BASE_JOIN_SELECT + " WHERE r.customer_policy_id = ? ORDER BY r.renewal_date DESC";
        return jdbcTemplate.query(sql, renewalRowMapper, customerPolicyId);
    }

    @Override
    public List<Renewal> findByCustomerId(Integer customerId) {
        String sql = BASE_JOIN_SELECT + " WHERE cp.customer_id = ? ORDER BY r.renewal_date DESC";
        return jdbcTemplate.query(sql, renewalRowMapper, customerId);
    }

    @Override
    public List<Renewal> findByProviderId(Integer providerId) {
        String sql = BASE_JOIN_SELECT + " WHERE p.provider_id = ? ORDER BY r.renewal_date DESC";
        return jdbcTemplate.query(sql, renewalRowMapper, providerId);
    }

    @Override
    public List<DueRenewalView> findDueRenewalsByCustomerId(Integer customerId) {
        String sql = """
                SELECT customer_policy_id, policy_number, customer_id, customer_name, policy_name, expiry_date
                FROM due_renewals
                WHERE customer_id = ?
                ORDER BY expiry_date ASC
                """;
        return jdbcTemplate.query(sql, dueRenewalRowMapper, customerId);
    }

    @Override
    public boolean hasPendingRenewal(Integer customerPolicyId) {
        String sql = "SELECT COUNT(*) FROM renewals WHERE customer_policy_id = ? AND status = 'PENDING'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, customerPolicyId);
        return count != null && count > 0;
    }

    @Override
    public boolean updateRenewalStatus(Integer renewalId, RenewalStatus status, String remarks) {
        String sql = "UPDATE renewals SET status = ?, remarks = ? WHERE renewal_id = ?";
        return jdbcTemplate.update(sql, status.name(), remarks, renewalId) > 0;
    }
}
