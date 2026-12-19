package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.ClaimDAO;
import com.apnainsurance.entity.Claim;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.view.ClaimTrackingView;
import com.apnainsurance.enums.ClaimStatus;
import com.apnainsurance.enums.PaymentStatus;
import java.sql.Date;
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
public class ClaimDAOImpl implements ClaimDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_JOIN_SELECT = """
            SELECT cl.claim_id, cl.customer_policy_id, cl.claim_type, cl.incident_date,
                   cl.claim_amount, cl.description, cl.provider_remarks, cl.submission_date,
                   cl.status, cl.payment_status,
                   cp.policy_number, cp.customer_id, cp.policy_id,
                   c.user_id AS customer_user_id, c.first_name, c.last_name,
                   p.policy_name, p.coverage_amount,
                   pr.provider_id, pr.user_id AS provider_user_id, pr.company_name
            FROM claims cl
            JOIN customer_policies cp ON cl.customer_policy_id = cp.customer_policy_id
            JOIN customers c ON cp.customer_id = c.customer_id
            JOIN policies p ON cp.policy_id = p.policy_id
            JOIN providers pr ON p.provider_id = pr.provider_id
            """;

    private final RowMapper<Claim> claimRowMapper = (rs, rowNum) -> {
        Claim claim = new Claim();
        claim.setClaimId(rs.getInt("claim_id"));
        claim.setCustomerPolicyId(rs.getInt("customer_policy_id"));
        claim.setClaimType(rs.getString("claim_type"));

        Date incidentDate = rs.getDate("incident_date");
        if (incidentDate != null) {
            claim.setIncidentDate(incidentDate.toLocalDate());
        }
        claim.setClaimAmount(rs.getBigDecimal("claim_amount"));
        claim.setDescription(rs.getString("description"));
        claim.setProviderRemarks(rs.getString("provider_remarks"));

        Timestamp submissionDate = rs.getTimestamp("submission_date");
        if (submissionDate != null) {
            claim.setSubmissionDate(submissionDate.toLocalDateTime());
        }
        claim.setStatus(ClaimStatus.valueOf(rs.getString("status")));
        claim.setPaymentStatus(PaymentStatus.valueOf(rs.getString("payment_status")));

        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setUserId(rs.getInt("customer_user_id"));
        customer.setFirstName(rs.getString("first_name"));
        customer.setLastName(rs.getString("last_name"));

        Provider provider = new Provider();
        provider.setProviderId(rs.getInt("provider_id"));
        provider.setUserId(rs.getInt("provider_user_id"));
        provider.setCompanyName(rs.getString("company_name"));

        Policy policy = new Policy();
        policy.setPolicyId(rs.getInt("policy_id"));
        policy.setProviderId(rs.getInt("provider_id"));
        policy.setPolicyName(rs.getString("policy_name"));
        policy.setCoverageAmount(rs.getBigDecimal("coverage_amount"));
        policy.setProvider(provider);

        CustomerPolicy cp = new CustomerPolicy();
        cp.setCustomerPolicyId(rs.getInt("customer_policy_id"));
        cp.setCustomerId(rs.getInt("customer_id"));
        cp.setPolicyId(rs.getInt("policy_id"));
        cp.setPolicyNumber(rs.getString("policy_number"));
        cp.setCustomer(customer);
        cp.setPolicy(policy);
        claim.setCustomerPolicy(cp);

        return claim;
    };

    private final RowMapper<ClaimTrackingView> trackingViewRowMapper = (rs, rowNum) -> {
        ClaimTrackingView view = new ClaimTrackingView();
        view.setClaimId(rs.getInt("claim_id"));
        view.setPolicyNumber(rs.getString("policy_number"));
        view.setClaimType(rs.getString("claim_type"));
        view.setClaimAmount(rs.getBigDecimal("claim_amount"));
        Timestamp submissionDate = rs.getTimestamp("submission_date");
        if (submissionDate != null) {
            view.setSubmissionDate(submissionDate.toLocalDateTime());
        }
        view.setStatus(ClaimStatus.valueOf(rs.getString("status")));
        return view;
    };

    public ClaimDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Claim save(Claim claim) {
        String sql = """
                INSERT INTO claims (
                    customer_policy_id, claim_type, incident_date, claim_amount,
                    description, provider_remarks, status, payment_status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"claim_id"});
            ps.setInt(1, claim.getCustomerPolicyId());
            ps.setString(2, claim.getClaimType());
            ps.setDate(3, Date.valueOf(claim.getIncidentDate()));
            ps.setBigDecimal(4, claim.getClaimAmount());
            ps.setString(5, claim.getDescription());
            ps.setString(6, claim.getProviderRemarks());
            ps.setString(7, (claim.getStatus() != null
                    ? claim.getStatus() : ClaimStatus.CLAIM_SUBMITTED).name());
            ps.setString(8, (claim.getPaymentStatus() != null
                    ? claim.getPaymentStatus() : PaymentStatus.PENDING).name());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            claim.setClaimId(keyHolder.getKey().intValue());
        }
        return findById(claim.getClaimId()).orElse(claim);
    }

    @Override
    public Optional<Claim> findById(Integer claimId) {
        String sql = BASE_JOIN_SELECT + " WHERE cl.claim_id = ?";
        List<Claim> results = jdbcTemplate.query(sql, claimRowMapper, claimId);
        return results.stream().findFirst();
    }

    @Override
    public List<Claim> findAll() {
        String sql = BASE_JOIN_SELECT + " ORDER BY cl.submission_date DESC";
        return jdbcTemplate.query(sql, claimRowMapper);
    }

    @Override
    public boolean update(Claim claim) {
        String sql = """
                UPDATE claims
                SET claim_type = ?, incident_date = ?, claim_amount = ?, description = ?,
                    provider_remarks = ?, status = ?, payment_status = ?
                WHERE claim_id = ?
                """;
        return jdbcTemplate.update(sql,
                claim.getClaimType(),
                Date.valueOf(claim.getIncidentDate()),
                claim.getClaimAmount(),
                claim.getDescription(),
                claim.getProviderRemarks(),
                claim.getStatus().name(),
                claim.getPaymentStatus().name(),
                claim.getClaimId()) > 0;
    }

    @Override
    public boolean deleteById(Integer claimId) {
        String sql = "DELETE FROM claims WHERE claim_id = ?";
        return jdbcTemplate.update(sql, claimId) > 0;
    }

    @Override
    public List<Claim> findByCustomerPolicyId(Integer customerPolicyId) {
        String sql = BASE_JOIN_SELECT + " WHERE cl.customer_policy_id = ? ORDER BY cl.submission_date DESC";
        return jdbcTemplate.query(sql, claimRowMapper, customerPolicyId);
    }

    @Override
    public List<Claim> findByCustomerId(Integer customerId) {
        String sql = BASE_JOIN_SELECT + " WHERE cp.customer_id = ? ORDER BY cl.submission_date DESC";
        return jdbcTemplate.query(sql, claimRowMapper, customerId);
    }

    @Override
    public List<Claim> findByProviderId(Integer providerId) {
        String sql = BASE_JOIN_SELECT + " WHERE p.provider_id = ? ORDER BY cl.submission_date DESC";
        return jdbcTemplate.query(sql, claimRowMapper, providerId);
    }

    @Override
    public List<ClaimTrackingView> findClaimTrackingByCustomerId(Integer customerId) {
        String sql = """
                SELECT ctv.claim_id, ctv.policy_number, ctv.claim_type,
                       ctv.claim_amount, ctv.submission_date, ctv.status
                FROM claim_tracking_view ctv
                JOIN customer_policies cp ON ctv.policy_number = cp.policy_number
                WHERE cp.customer_id = ?
                ORDER BY ctv.submission_date DESC
                """;
        return jdbcTemplate.query(sql, trackingViewRowMapper, customerId);
    }

    @Override
    public boolean updateClaimStatus(Integer claimId, ClaimStatus status,
                                     String providerRemarks, PaymentStatus paymentStatus) {
        String sql = "UPDATE claims SET status = ?, provider_remarks = ?, payment_status = ? WHERE claim_id = ?";
        return jdbcTemplate.update(sql, status.name(), providerRemarks, paymentStatus.name(), claimId) > 0;
    }
}
