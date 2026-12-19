package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.RecommendationDAO;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.Recommendation;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class RecommendationDAOImpl implements RecommendationDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_JOIN_SELECT = """
            SELECT r.recommendation_id, r.customer_id, r.policy_id, r.recommendation_reason,
                   p.product_code, p.policy_name, p.coverage_amount, p.premium_amount, p.duration_months,
                   pr.provider_id, pr.company_name
            FROM recommendations r
            JOIN policies p ON r.policy_id = p.policy_id
            JOIN providers pr ON p.provider_id = pr.provider_id
            """;

    private final RowMapper<Recommendation> recommendationRowMapper = (rs, rowNum) -> {
        Recommendation rec = new Recommendation();
        rec.setRecommendationId(rs.getInt("recommendation_id"));
        rec.setCustomerId(rs.getInt("customer_id"));
        rec.setPolicyId(rs.getInt("policy_id"));
        rec.setRecommendationReason(rs.getString("recommendation_reason"));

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
        rec.setPolicy(policy);

        return rec;
    };

    public RecommendationDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Recommendation save(Recommendation recommendation) {
        String sql = """
                INSERT INTO recommendations (customer_id, policy_id, recommendation_reason)
                VALUES (?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"recommendation_id"});
            ps.setInt(1, recommendation.getCustomerId());
            ps.setInt(2, recommendation.getPolicyId());
            ps.setString(3, recommendation.getRecommendationReason());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            recommendation.setRecommendationId(keyHolder.getKey().intValue());
        }
        return findById(recommendation.getRecommendationId()).orElse(recommendation);
    }

    @Override
    public Optional<Recommendation> findById(Integer recommendationId) {
        String sql = BASE_JOIN_SELECT + " WHERE r.recommendation_id = ?";
        List<Recommendation> results = jdbcTemplate.query(sql, recommendationRowMapper, recommendationId);
        return results.stream().findFirst();
    }

    @Override
    public List<Recommendation> findAll() {
        String sql = BASE_JOIN_SELECT + " ORDER BY r.recommendation_id DESC";
        return jdbcTemplate.query(sql, recommendationRowMapper);
    }

    @Override
    public boolean update(Recommendation recommendation) {
        String sql = "UPDATE recommendations SET recommendation_reason = ? WHERE recommendation_id = ?";
        return jdbcTemplate.update(sql,
                recommendation.getRecommendationReason(),
                recommendation.getRecommendationId()) > 0;
    }

    @Override
    public boolean deleteById(Integer recommendationId) {
        String sql = "DELETE FROM recommendations WHERE recommendation_id = ?";
        return jdbcTemplate.update(sql, recommendationId) > 0;
    }

    @Override
    public List<Recommendation> findByCustomerId(Integer customerId) {
        String sql = BASE_JOIN_SELECT + " WHERE r.customer_id = ? AND p.status = 'ACTIVE' ORDER BY r.recommendation_id DESC";
        return jdbcTemplate.query(sql, recommendationRowMapper, customerId);
    }
}
