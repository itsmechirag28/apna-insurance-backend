package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.Notification;
import java.util.List;

public interface NotificationDAO extends BaseDAO<Notification, Integer> {
    List<Notification> findByUserId(Integer userId);
    List<Notification> findUnreadByUserId(Integer userId);
    int countUnreadByUserId(Integer userId);
    boolean markAsRead(Integer notificationId, Integer userId);
    int markAllAsReadByUserId(Integer userId);
}
