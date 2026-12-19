package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.ApprovalStatus;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;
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
public class ProviderDAOImpl implements ProviderDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_JOIN_SELECT = """
            SELECT p.provider_id, p.user_id, p.company_name, p.registration_no, p.gst_no,
                   p.contact_number, p.company_address, p.website_url, p.approval_status,
                   p.rejection_reason, p.created_at,
                   u.email, u.role, u.status AS user_status, u.created_at AS user_created_at
            FROM providers p
            JOIN users u ON p.user_id = u.user_id
            """;

    private final RowMapper<Provider> providerRowMapper = (rs, rowNum) -> {
        Provider provider = new Provider();
        provider.setProviderId(rs.getInt("provider_id"));
        provider.setUserId(rs.getInt("user_id"));
        provider.setCompanyName(rs.getString("company_name"));
        provider.setRegistrationNo(rs.getString("registration_no"));
        provider.setGstNo(rs.getString("gst_no"));
        provider.setContactNumber(rs.getString("contact_number"));
        provider.setCompanyAddress(rs.getString("company_address"));
        provider.setWebsiteUrl(rs.getString("website_url"));
        provider.setApprovalStatus(ApprovalStatus.valueOf(rs.getString("approval_status")));
        provider.setRejectionReason(rs.getString("rejection_reason"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            provider.setCreatedAt(createdAt.toLocalDateTime());
        }

        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setEmail(rs.getString("email"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        user.setStatus(UserStatus.valueOf(rs.getString("user_status")));
        Timestamp userCreatedAt = rs.getTimestamp("user_created_at");
        if (userCreatedAt != null) {
            user.setCreatedAt(userCreatedAt.toLocalDateTime());
        }
        provider.setUser(user);
        return provider;
    };

    public ProviderDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Provider save(Provider provider) {
        String sql = """
                INSERT INTO providers (user_id, company_name, registration_no, gst_no, contact_number,
                                       company_address, website_url, approval_status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"provider_id"});
            ps.setInt(1, provider.getUserId());
            ps.setString(2, provider.getCompanyName());
            ps.setString(3, provider.getRegistrationNo());
            ps.setString(4, provider.getGstNo());
            ps.setString(5, provider.getContactNumber());
            ps.setString(6, provider.getCompanyAddress());
            ps.setString(7, provider.getWebsiteUrl());
            ps.setString(8, (provider.getApprovalStatus() != null
                    ? provider.getApprovalStatus() : ApprovalStatus.PENDING).name());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            provider.setProviderId(keyHolder.getKey().intValue());
        }
        return findById(provider.getProviderId()).orElse(provider);
    }

    @Override
    public Optional<Provider> findById(Integer providerId) {
        String sql = BASE_JOIN_SELECT + " WHERE p.provider_id = ?";
        List<Provider> results = jdbcTemplate.query(sql, providerRowMapper, providerId);
        return results.stream().findFirst();
    }

    @Override
    public List<Provider> findAll() {
        String sql = BASE_JOIN_SELECT + " ORDER BY p.created_at DESC";
        return jdbcTemplate.query(sql, providerRowMapper);
    }

    @Override
    public boolean update(Provider provider) {
        String sql = """
                UPDATE providers
                SET company_name = ?, contact_number = ?, company_address = ?, website_url = ?
                WHERE provider_id = ?
                """;
        return jdbcTemplate.update(sql,
                provider.getCompanyName(),
                provider.getContactNumber(),
                provider.getCompanyAddress(),
                provider.getWebsiteUrl(),
                provider.getProviderId()) > 0;
    }

    @Override
    public boolean deleteById(Integer providerId) {
        String sql = "DELETE FROM providers WHERE provider_id = ?";
        return jdbcTemplate.update(sql, providerId) > 0;
    }

    @Override
    public Optional<Provider> findByUserId(Integer userId) {
        String sql = BASE_JOIN_SELECT + " WHERE p.user_id = ?";
        List<Provider> results = jdbcTemplate.query(sql, providerRowMapper, userId);
        return results.stream().findFirst();
    }

    @Override
    public boolean existsByRegistrationNo(String registrationNo) {
        String sql = "SELECT COUNT(*) FROM providers WHERE LOWER(registration_no) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, registrationNo);
        return count != null && count > 0;
    }

    @Override
    public boolean existsByGstNo(String gstNo) {
        String sql = "SELECT COUNT(*) FROM providers WHERE LOWER(gst_no) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, gstNo);
        return count != null && count > 0;
    }

    @Override
    public List<Provider> findByApprovalStatus(ApprovalStatus approvalStatus) {
        String sql = BASE_JOIN_SELECT + " WHERE p.approval_status = ? ORDER BY p.created_at DESC";
        return jdbcTemplate.query(sql, providerRowMapper, approvalStatus.name());
    }

    @Override
    public boolean updateApprovalStatus(Integer providerId, ApprovalStatus approvalStatus, String rejectionReason) {
        String sql = "UPDATE providers SET approval_status = ?, rejection_reason = ? WHERE provider_id = ?";
        return jdbcTemplate.update(sql, approvalStatus.name(), rejectionReason, providerId) > 0;
    }
}
