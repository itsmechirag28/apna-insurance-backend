package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.NotificationDAO;
import com.apnainsurance.entity.Notification;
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
public class NotificationDAOImpl implements NotificationDAO {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Notification> notificationRowMapper = (rs, rowNum) -> {
        Notification notification = new Notification();
        notification.setNotificationId(rs.getInt("notification_id"));
        notification.setUserId(rs.getInt("user_id"));
        notification.setTitle(rs.getString("title"));
        notification.setMessage(rs.getString("message"));
        notification.setIsRead(rs.getBoolean("is_read"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            notification.setCreatedAt(createdAt.toLocalDateTime());
        }
        return notification;
    };

    public NotificationDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Notification save(Notification notification) {
        String sql = "INSERT INTO notifications (user_id, title, message, is_read) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"notification_id"});
            ps.setInt(1, notification.getUserId());
            ps.setString(2, notification.getTitle());
            ps.setString(3, notification.getMessage());
            ps.setBoolean(4, notification.getIsRead() != null && notification.getIsRead());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            notification.setNotificationId(keyHolder.getKey().intValue());
        }
        return findById(notification.getNotificationId()).orElse(notification);
    }

    @Override
    public Optional<Notification> findById(Integer notificationId) {
        String sql = "SELECT notification_id, user_id, title, message, is_read, created_at FROM notifications WHERE notification_id = ?";
        List<Notification> results = jdbcTemplate.query(sql, notificationRowMapper, notificationId);
        return results.stream().findFirst();
    }

    @Override
    public List<Notification> findAll() {
        String sql = "SELECT notification_id, user_id, title, message, is_read, created_at FROM notifications ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, notificationRowMapper);
    }

    @Override
    public boolean update(Notification notification) {
        String sql = "UPDATE notifications SET title = ?, message = ?, is_read = ? WHERE notification_id = ?";
        return jdbcTemplate.update(sql,
                notification.getTitle(),
                notification.getMessage(),
                notification.getIsRead(),
                notification.getNotificationId()) > 0;
    }

    @Override
    public boolean deleteById(Integer notificationId) {
        String sql = "DELETE FROM notifications WHERE notification_id = ?";
        return jdbcTemplate.update(sql, notificationId) > 0;
    }

    @Override
    public List<Notification> findByUserId(Integer userId) {
        String sql = """
                SELECT notification_id, user_id, title, message, is_read, created_at
                FROM notifications
                WHERE user_id = ?
                ORDER BY created_at DESC, notification_id DESC
                """;
        return jdbcTemplate.query(sql, notificationRowMapper, userId);
    }

    @Override
    public List<Notification> findUnreadByUserId(Integer userId) {
        String sql = """
                SELECT notification_id, user_id, title, message, is_read, created_at
                FROM notifications
                WHERE user_id = ? AND is_read = FALSE
                ORDER BY created_at DESC, notification_id DESC
                """;
        return jdbcTemplate.query(sql, notificationRowMapper, userId);
    }

    @Override
    public int countUnreadByUserId(Integer userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
        return count != null ? count : 0;
    }

    @Override
    public boolean markAsRead(Integer notificationId, Integer userId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE notification_id = ? AND user_id = ?";
        return jdbcTemplate.update(sql, notificationId, userId) > 0;
    }

    @Override
    public int markAllAsReadByUserId(Integer userId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ? AND is_read = FALSE";
        return jdbcTemplate.update(sql, userId);
    }
}
