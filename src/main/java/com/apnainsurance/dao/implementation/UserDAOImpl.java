package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.User;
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
public class UserDAOImpl implements UserDAO {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        user.setStatus(UserStatus.valueOf(rs.getString("status")));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }
        return user;
    };

    public UserDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (email, password_hash, role, status) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"user_id"});
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole().name());
            ps.setString(4, (user.getStatus() != null ? user.getStatus() : UserStatus.ACTIVE).name());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            user.setUserId(keyHolder.getKey().intValue());
        }
        return findById(user.getUserId()).orElse(user);
    }

    @Override
    public Optional<User> findById(Integer userId) {
        String sql = "SELECT user_id, email, password_hash, role, status, created_at FROM users WHERE user_id = ?";
        List<User> results = jdbcTemplate.query(sql, userRowMapper, userId);
        return results.stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT user_id, email, password_hash, role, status, created_at FROM users ORDER BY user_id ASC";
        return jdbcTemplate.query(sql, userRowMapper);
    }

    @Override
    public boolean update(User user) {
        String sql = "UPDATE users SET email = ?, role = ?, status = ? WHERE user_id = ?";
        int rows = jdbcTemplate.update(sql,
                user.getEmail(),
                user.getRole().name(),
                user.getStatus().name(),
                user.getUserId());
        return rows > 0;
    }

    @Override
    public boolean deleteById(Integer userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        return jdbcTemplate.update(sql, userId) > 0;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT user_id, email, password_hash, role, status, created_at FROM users WHERE LOWER(email) = LOWER(?)";
        List<User> results = jdbcTemplate.query(sql, userRowMapper, email);
        return results.stream().findFirst();
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    @Override
    public List<User> findByRole(UserRole role) {
        String sql = "SELECT user_id, email, password_hash, role, status, created_at FROM users WHERE role = ? ORDER BY user_id ASC";
        return jdbcTemplate.query(sql, userRowMapper, role.name());
    }

    @Override
    public boolean updateStatus(Integer userId, UserStatus status) {
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";
        return jdbcTemplate.update(sql, status.name(), userId) > 0;
    }

    @Override
    public boolean updatePassword(Integer userId, String newPasswordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        return jdbcTemplate.update(sql, newPasswordHash, userId) > 0;
    }
}
