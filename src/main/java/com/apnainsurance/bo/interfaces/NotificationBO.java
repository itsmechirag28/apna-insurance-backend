package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.Notification;
import java.util.List;
public interface NotificationBO {
    Notification sendNotification(Integer recipientUserId, String title, String message);
    void notifyAllAdmins(String title, String message);
    List<Notification> getUserNotifications(Integer userId);
    List<Notification> getUnreadUserNotifications(Integer userId);
    int getUnreadCount(Integer userId);
    boolean markNotificationAsRead(Integer notificationId, Integer userId);
    int markAllNotificationsAsRead(Integer userId);
}
