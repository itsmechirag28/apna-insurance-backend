package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.CustomerPolicyDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.CustomerPolicyStatus;
import com.apnainsurance.enums.PaymentFrequency;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerPolicyDAOImpl implements CustomerPolicyDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_JOIN_SELECT = """
            SELECT cp.customer_policy_id, cp.customer_id, cp.policy_id, cp.policy_number,
                   cp.purchase_date, cp.expiry_date, cp.premium_paid, cp.status,
                   c.user_id AS customer_user_id, c.first_name, c.last_name, c.mobile,
                   p.product_code, p.policy_name, p.coverage_amount, p.premium_amount,
                   p.premium_payment_frequency, p.duration_months,
                   pr.provider_id, pr.user_id AS provider_user_id, pr.company_name
            FROM customer_policies cp
            JOIN customers c ON cp.customer_id = c.customer_id
            JOIN policies p ON cp.policy_id = p.policy_id
            JOIN providers pr ON p.provider_id = pr.provider_id
            """;

    private final RowMapper<CustomerPolicy> customerPolicyRowMapper = (rs, rowNum) -> {
        CustomerPolicy cp = new CustomerPolicy();
        cp.setCustomerPolicyId(rs.getInt("customer_policy_id"));
        cp.setCustomerId(rs.getInt("customer_id"));
        cp.setPolicyId(rs.getInt("policy_id"));
        cp.setPolicyNumber(rs.getString("policy_number"));

        Date purchaseDate = rs.getDate("purchase_date");
        if (purchaseDate != null) {
            cp.setPurchaseDate(purchaseDate.toLocalDate());
        }
        Date expiryDate = rs.getDate("expiry_date");
        if (expiryDate != null) {
            cp.setExpiryDate(expiryDate.toLocalDate());
        }
        cp.setPremiumPaid(rs.getBigDecimal("premium_paid"));
        cp.setStatus(CustomerPolicyStatus.valueOf(rs.getString("status")));

        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setUserId(rs.getInt("customer_user_id"));
        customer.setFirstName(rs.getString("first_name"));
        customer.setLastName(rs.getString("last_name"));
        customer.setMobile(rs.getString("mobile"));
        cp.setCustomer(customer);

        Provider provider = new Provider();
        provider.setProviderId(rs.getInt("provider_id"));
        provider.setUserId(rs.getInt("provider_user_id"));
        provider.setCompanyName(rs.getString("company_name"));

        Policy policy = new Policy();
        policy.setPolicyId(rs.getInt("policy_id"));
        policy.setProviderId(rs.getInt("provider_id"));
        policy.setProductCode(rs.getString("product_code"));
        policy.setPolicyName(rs.getString("policy_name"));
        policy.setCoverageAmount(rs.getBigDecimal("coverage_amount"));
        policy.setPremiumAmount(rs.getBigDecimal("premium_amount"));
        policy.setPremiumPaymentFrequency(
                PaymentFrequency.valueOf(rs.getString("premium_payment_frequency")));
        policy.setDurationMonths(rs.getInt("duration_months"));
        policy.setProvider(provider);
        cp.setPolicy(policy);

        return cp;
    };

    public CustomerPolicyDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public CustomerPolicy save(CustomerPolicy cp) {
        String sql = """
                INSERT INTO customer_policies (
                    customer_id, policy_id, policy_number, purchase_date, expiry_date, premium_paid, status
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"customer_policy_id"});
            ps.setInt(1, cp.getCustomerId());
            ps.setInt(2, cp.getPolicyId());
            ps.setString(3, cp.getPolicyNumber());
            ps.setDate(4, Date.valueOf(cp.getPurchaseDate()));
            ps.setDate(5, Date.valueOf(cp.getExpiryDate()));
            ps.setBigDecimal(6, cp.getPremiumPaid() != null ? cp.getPremiumPaid() : BigDecimal.ZERO);
            ps.setString(7, (cp.getStatus() != null
                    ? cp.getStatus() : CustomerPolicyStatus.PENDING_PAYMENT).name());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            cp.setCustomerPolicyId(keyHolder.getKey().intValue());
        }
        return findById(cp.getCustomerPolicyId()).orElse(cp);
    }

    @Override
    public Optional<CustomerPolicy> findById(Integer customerPolicyId) {
        String sql = BASE_JOIN_SELECT + " WHERE cp.customer_policy_id = ?";
        List<CustomerPolicy> results = jdbcTemplate.query(sql, customerPolicyRowMapper, customerPolicyId);
        return results.stream().findFirst();
    }

    @Override
    public List<CustomerPolicy> findAll() {
        String sql = BASE_JOIN_SELECT + " ORDER BY cp.purchase_date DESC, cp.customer_policy_id DESC";
        return jdbcTemplate.query(sql, customerPolicyRowMapper);
    }

    @Override
    public boolean update(CustomerPolicy cp) {
        String sql = """
                UPDATE customer_policies
                SET purchase_date = ?, expiry_date = ?, premium_paid = ?, status = ?
                WHERE customer_policy_id = ?
                """;
        return jdbcTemplate.update(sql,
                Date.valueOf(cp.getPurchaseDate()),
                Date.valueOf(cp.getExpiryDate()),
                cp.getPremiumPaid(),
                cp.getStatus().name(),
                cp.getCustomerPolicyId()) > 0;
    }

    @Override
    public boolean deleteById(Integer customerPolicyId) {
        String sql = "DELETE FROM customer_policies WHERE customer_policy_id = ?";
        return jdbcTemplate.update(sql, customerPolicyId) > 0;
    }

    @Override
    public Optional<CustomerPolicy> findByPolicyNumber(String policyNumber) {
        String sql = BASE_JOIN_SELECT + " WHERE cp.policy_number = ?";
        List<CustomerPolicy> results = jdbcTemplate.query(sql, customerPolicyRowMapper, policyNumber);
        return results.stream().findFirst();
    }

    @Override
    public List<CustomerPolicy> findByCustomerId(Integer customerId) {
        String sql = BASE_JOIN_SELECT + " WHERE cp.customer_id = ? ORDER BY cp.purchase_date DESC";
        return jdbcTemplate.query(sql, customerPolicyRowMapper, customerId);
    }

    @Override
    public List<CustomerPolicy> findByProviderId(Integer providerId) {
        String sql = BASE_JOIN_SELECT + " WHERE p.provider_id = ? ORDER BY cp.purchase_date DESC";
        return jdbcTemplate.query(sql, customerPolicyRowMapper, providerId);
    }

    @Override
    public boolean existsActivePolicyForCustomer(Integer customerId, Integer policyId) {
        String sql = """
                SELECT COUNT(*) FROM customer_policies
                WHERE customer_id = ? AND policy_id = ? AND status = 'ACTIVE'
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, customerId, policyId);
        return count != null && count > 0;
    }

    @Override
    public boolean updateStatus(Integer customerPolicyId, CustomerPolicyStatus status) {
        String sql = "UPDATE customer_policies SET status = ? WHERE customer_policy_id = ?";
        return jdbcTemplate.update(sql, status.name(), customerPolicyId) > 0;
    }

    @Override
    public boolean updateExpiryAndStatus(Integer customerPolicyId, LocalDate newExpiryDate,
                                         BigDecimal additionalPremiumPaid, CustomerPolicyStatus status) {
        String sql = """
                UPDATE customer_policies
                SET expiry_date = ?, premium_paid = premium_paid + ?, status = ?
                WHERE customer_policy_id = ?
                """;
        return jdbcTemplate.update(sql,
                Date.valueOf(newExpiryDate),
                additionalPremiumPaid,
                status.name(),
                customerPolicyId) > 0;
    }
}
