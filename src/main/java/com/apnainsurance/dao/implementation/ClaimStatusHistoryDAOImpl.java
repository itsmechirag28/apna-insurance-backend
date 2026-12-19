package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.ClaimStatusHistoryDAO;
import com.apnainsurance.entity.ClaimStatusHistory;
import com.apnainsurance.enums.ClaimStatus;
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
public class ClaimStatusHistoryDAOImpl implements ClaimStatusHistoryDAO {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ClaimStatusHistory> historyRowMapper = (rs, rowNum) -> {
        ClaimStatusHistory history = new ClaimStatusHistory();
        history.setHistoryId(rs.getInt("history_id"));
        history.setClaimId(rs.getInt("claim_id"));
        history.setStatus(ClaimStatus.valueOf(rs.getString("status")));
        history.setComments(rs.getString("comments"));
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            history.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        return history;
    };

    public ClaimStatusHistoryDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ClaimStatusHistory save(ClaimStatusHistory history) {
        String sql = "INSERT INTO claim_status_history (claim_id, status, comments) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"history_id"});
            ps.setInt(1, history.getClaimId());
            ps.setString(2, history.getStatus().name());
            ps.setString(3, history.getComments());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            history.setHistoryId(keyHolder.getKey().intValue());
        }
        return findById(history.getHistoryId()).orElse(history);
    }

    @Override
    public Optional<ClaimStatusHistory> findById(Integer historyId) {
        String sql = "SELECT history_id, claim_id, status, comments, updated_at FROM claim_status_history WHERE history_id = ?";
        List<ClaimStatusHistory> results = jdbcTemplate.query(sql, historyRowMapper, historyId);
        return results.stream().findFirst();
    }

    @Override
    public List<ClaimStatusHistory> findAll() {
        String sql = "SELECT history_id, claim_id, status, comments, updated_at FROM claim_status_history ORDER BY updated_at ASC";
        return jdbcTemplate.query(sql, historyRowMapper);
    }

    @Override
    public boolean update(ClaimStatusHistory history) {
        String sql = "UPDATE claim_status_history SET status = ?, comments = ? WHERE history_id = ?";
        return jdbcTemplate.update(sql,
                history.getStatus().name(),
                history.getComments(),
                history.getHistoryId()) > 0;
    }

    @Override
    public boolean deleteById(Integer historyId) {
        String sql = "DELETE FROM claim_status_history WHERE history_id = ?";
        return jdbcTemplate.update(sql, historyId) > 0;
    }

    @Override
    public List<ClaimStatusHistory> findByClaimId(Integer claimId) {
        String sql = """
                SELECT history_id, claim_id, status, comments, updated_at
                FROM claim_status_history
                WHERE claim_id = ?
                ORDER BY updated_at ASC, history_id ASC
                """;
        return jdbcTemplate.query(sql, historyRowMapper, claimId);
    }
}
