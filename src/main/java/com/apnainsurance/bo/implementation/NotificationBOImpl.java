package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.dao.interfaces.NotificationDAO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.Notification;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.ResourceNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationBOImpl implements NotificationBO {

    private final NotificationDAO notificationDAO;
    private final UserDAO userDAO;

    public NotificationBOImpl(NotificationDAO notificationDAO, UserDAO userDAO) {
        this.notificationDAO = notificationDAO;
        this.userDAO = userDAO;
    }

    @Override
    @Transactional
    public Notification sendNotification(Integer recipientUserId, String title, String message) {
        if (recipientUserId == null) {
            throw new BusinessValidationException("Recipient user ID is required");
        }
        if (title == null || title.isBlank() || message == null || message.isBlank()) {
            throw new BusinessValidationException("Notification title and message cannot be empty");
        }
        userDAO.findById(recipientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", recipientUserId));

        Notification notification = new Notification();
        notification.setUserId(recipientUserId);
        notification.setTitle(title.trim());
        notification.setMessage(message.trim());
        notification.setIsRead(false);
        return notificationDAO.save(notification);
    }

    @Override
    @Transactional
    public void notifyAllAdmins(String title, String message) {
        List<User> admins = userDAO.findByRole(UserRole.ADMIN);
        for (User admin : admins) {
            Notification notification = new Notification();
            notification.setUserId(admin.getUserId());
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setIsRead(false);
            notificationDAO.save(notification);
        }
    }

    @Override
    public List<Notification> getUserNotifications(Integer userId) {
        return notificationDAO.findByUserId(userId);
    }

    @Override
    public List<Notification> getUnreadUserNotifications(Integer userId) {
        return notificationDAO.findUnreadByUserId(userId);
    }

    @Override
    public int getUnreadCount(Integer userId) {
        return notificationDAO.countUnreadByUserId(userId);
    }

    @Override
    @Transactional
    public boolean markNotificationAsRead(Integer notificationId, Integer userId) {
        Notification notification = notificationDAO.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "notificationId", notificationId));
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessValidationException("Notification does not belong to the requesting user");
        }
        return notificationDAO.markAsRead(notificationId, userId);
    }

    @Override
    @Transactional
    public int markAllNotificationsAsRead(Integer userId) {
        return notificationDAO.markAllAsReadByUserId(userId);
    }
}
