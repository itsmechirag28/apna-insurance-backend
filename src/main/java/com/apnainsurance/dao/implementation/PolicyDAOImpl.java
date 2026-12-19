package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.PolicyDAO;
import com.apnainsurance.entity.InsuranceCategory;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.PaymentFrequency;
import com.apnainsurance.enums.PolicyStatus;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class PolicyDAOImpl implements PolicyDAO {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    private static final String BASE_JOIN_SELECT = """
            SELECT p.policy_id, p.provider_id, p.category_id, p.product_code, p.policy_name,
                   p.coverage_amount, p.min_sum_insured, p.max_sum_insured, p.premium_amount,
                   p.premium_payment_frequency, p.duration_months, p.min_age, p.max_age,
                   p.description, p.eligibility_criteria, p.key_benefits, p.coverage_details,
                   p.exclusions, p.terms_conditions, p.status, p.created_at,
                   pr.company_name, pr.registration_no, pr.contact_number,
                   ic.category_name
            FROM policies p
            JOIN providers pr ON p.provider_id = pr.provider_id
            JOIN insurance_categories ic ON p.category_id = ic.category_id
            """;

    private final RowMapper<Policy> policyRowMapper = (rs, rowNum) -> {
        Policy policy = new Policy();
        policy.setPolicyId(rs.getInt("policy_id"));
        policy.setProviderId(rs.getInt("provider_id"));
        policy.setCategoryId(rs.getInt("category_id"));
        policy.setProductCode(rs.getString("product_code"));
        policy.setPolicyName(rs.getString("policy_name"));
        policy.setCoverageAmount(rs.getBigDecimal("coverage_amount"));
        policy.setMinSumInsured(rs.getBigDecimal("min_sum_insured"));
        policy.setMaxSumInsured(rs.getBigDecimal("max_sum_insured"));
        policy.setPremiumAmount(rs.getBigDecimal("premium_amount"));
        policy.setPremiumPaymentFrequency(
                PaymentFrequency.valueOf(rs.getString("premium_payment_frequency")));
        policy.setDurationMonths(rs.getInt("duration_months"));
        policy.setMinAge(rs.getInt("min_age"));
        policy.setMaxAge(rs.getInt("max_age"));
        policy.setDescription(rs.getString("description"));
        policy.setEligibilityCriteria(rs.getString("eligibility_criteria"));
        policy.setKeyBenefits(rs.getString("key_benefits"));
        policy.setCoverageDetails(rs.getString("coverage_details"));
        policy.setExclusions(rs.getString("exclusions"));
        policy.setTermsConditions(rs.getString("terms_conditions"));
        policy.setStatus(PolicyStatus.valueOf(rs.getString("status")));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            policy.setCreatedAt(createdAt.toLocalDateTime());
        }

        Provider provider = new Provider();
        provider.setProviderId(rs.getInt("provider_id"));
        provider.setCompanyName(rs.getString("company_name"));
        provider.setRegistrationNo(rs.getString("registration_no"));
        provider.setContactNumber(rs.getString("contact_number"));
        policy.setProvider(provider);

        InsuranceCategory category = new InsuranceCategory();
        category.setCategoryId(rs.getInt("category_id"));
        category.setCategoryName(rs.getString("category_name"));
        policy.setCategory(category);

        return policy;
    };

    public PolicyDAOImpl(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    @Override
    public Policy save(Policy policy) {
        String sql = """
                INSERT INTO policies (
                    provider_id, category_id, product_code, policy_name, coverage_amount,
                    min_sum_insured, max_sum_insured, premium_amount, premium_payment_frequency,
                    duration_months, min_age, max_age, description, eligibility_criteria,
                    key_benefits, coverage_details, exclusions, terms_conditions, status
                ) VALUES (?, 1, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"policy_id"});
            ps.setInt(1, policy.getProviderId());
            ps.setString(2, policy.getProductCode());
            ps.setString(3, policy.getPolicyName());
            ps.setBigDecimal(4, policy.getCoverageAmount());
            ps.setBigDecimal(5, policy.getMinSumInsured());
            ps.setBigDecimal(6, policy.getMaxSumInsured());
            ps.setBigDecimal(7, policy.getPremiumAmount());
            ps.setString(8, policy.getPremiumPaymentFrequency().name());
            ps.setInt(9, policy.getDurationMonths());
            ps.setInt(10, policy.getMinAge());
            ps.setInt(11, policy.getMaxAge());
            ps.setString(12, policy.getDescription());
            ps.setString(13, policy.getEligibilityCriteria());
            ps.setString(14, policy.getKeyBenefits());
            ps.setString(15, policy.getCoverageDetails());
            ps.setString(16, policy.getExclusions());
            ps.setString(17, policy.getTermsConditions());
            ps.setString(18, (policy.getStatus() != null
                    ? policy.getStatus() : PolicyStatus.PENDING_APPROVAL).name());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            policy.setPolicyId(keyHolder.getKey().intValue());
        }
        return findById(policy.getPolicyId()).orElse(policy);
    }

    @Override
    public Optional<Policy> findById(Integer policyId) {
        String sql = BASE_JOIN_SELECT + " WHERE p.policy_id = ? AND p.category_id = 1";
        List<Policy> results = jdbcTemplate.query(sql, policyRowMapper, policyId);
        return results.stream().findFirst();
    }

    @Override
    public List<Policy> findAll() {
        String sql = BASE_JOIN_SELECT + " WHERE p.category_id = 1 ORDER BY p.created_at DESC";
        return jdbcTemplate.query(sql, policyRowMapper);
    }

    @Override
    public boolean update(Policy policy) {
        String sql = """
                UPDATE policies
                SET policy_name = ?, coverage_amount = ?, min_sum_insured = ?, max_sum_insured = ?,
                    premium_amount = ?, premium_payment_frequency = ?, duration_months = ?,
                    min_age = ?, max_age = ?, description = ?, eligibility_criteria = ?,
                    key_benefits = ?, coverage_details = ?, exclusions = ?, terms_conditions = ?
                WHERE policy_id = ? AND category_id = 1
                """;
        int rows = jdbcTemplate.update(sql,
                policy.getPolicyName(),
                policy.getCoverageAmount(),
                policy.getMinSumInsured(),
                policy.getMaxSumInsured(),
                policy.getPremiumAmount(),
                policy.getPremiumPaymentFrequency().name(),
                policy.getDurationMonths(),
                policy.getMinAge(),
                policy.getMaxAge(),
                policy.getDescription(),
                policy.getEligibilityCriteria(),
                policy.getKeyBenefits(),
                policy.getCoverageDetails(),
                policy.getExclusions(),
                policy.getTermsConditions(),
                policy.getPolicyId());
        return rows > 0;
    }

    @Override
    public boolean deleteById(Integer policyId) {
        String sql = "DELETE FROM policies WHERE policy_id = ?";
        return jdbcTemplate.update(sql, policyId) > 0;
    }

    @Override
    public boolean existsByProductCode(String productCode) {
        String sql = "SELECT COUNT(*) FROM policies WHERE LOWER(product_code) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, productCode);
        return count != null && count > 0;
    }

    @Override
    public List<Policy> findByProviderId(Integer providerId) {
        String sql = BASE_JOIN_SELECT + " WHERE p.provider_id = ? AND p.category_id = 1 ORDER BY p.created_at DESC";
        return jdbcTemplate.query(sql, policyRowMapper, providerId);
    }

    @Override
    public List<Policy> findByStatus(PolicyStatus status) {
        String sql = BASE_JOIN_SELECT + " WHERE p.status = ? AND p.category_id = 1 ORDER BY p.created_at DESC";
        return jdbcTemplate.query(sql, policyRowMapper, status.name());
    }

    @Override
    public List<Policy> findActivePoliciesByIds(List<Integer> policyIds) {
        if (policyIds == null || policyIds.isEmpty()) {
            return Collections.emptyList();
        }
        String sql = BASE_JOIN_SELECT + """
                 WHERE p.category_id = 1
                   AND p.status = 'ACTIVE'
                   AND p.policy_id IN (:ids)
                 ORDER BY p.policy_id ASC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource("ids", policyIds);
        return namedParameterJdbcTemplate.query(sql, params, policyRowMapper);
    }

    @Override
    public List<Policy> searchActivePolicies(String keyword, BigDecimal maxPremium,
                                             BigDecimal minCoverage, Integer customerAge) {
        StringBuilder sql = new StringBuilder(BASE_JOIN_SELECT);
        sql.append(" WHERE p.category_id = 1 AND p.status = 'ACTIVE' ");

        MapSqlParameterSource params = new MapSqlParameterSource();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(p.policy_name) LIKE :kw OR LOWER(p.description) LIKE :kw OR LOWER(pr.company_name) LIKE :kw) ");
            params.addValue("kw", "%" + keyword.trim().toLowerCase() + "%");
        }
        if (maxPremium != null) {
            sql.append(" AND p.premium_amount <= :maxPremium ");
            params.addValue("maxPremium", maxPremium);
        }
        if (minCoverage != null) {
            sql.append(" AND p.coverage_amount >= :minCoverage ");
            params.addValue("minCoverage", minCoverage);
        }
        if (customerAge != null) {
            sql.append(" AND :age BETWEEN p.min_age AND p.max_age ");
            params.addValue("age", customerAge);
        }

        sql.append(" ORDER BY p.created_at DESC");
        return namedParameterJdbcTemplate.query(sql.toString(), params, policyRowMapper);
    }

    @Override
    public boolean updateStatus(Integer policyId, PolicyStatus status) {
        String sql = "UPDATE policies SET status = ? WHERE policy_id = ?";
        return jdbcTemplate.update(sql, status.name(), policyId) > 0;
    }
}
