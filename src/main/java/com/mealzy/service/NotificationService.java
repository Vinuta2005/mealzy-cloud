package com.mealzy.service;

import java.util.List;

import com.mealzy.dao.NotificationDAO;
import com.mealzy.model.Notification;

public class NotificationService {

    private NotificationDAO notificationDAO = new NotificationDAO();

    public boolean addNotification(Notification notification) {

        if (notification == null) {
            return false;
        }

        if (notification.getUserId() <= 0) {
            return false;
        }

        if (notification.getNotificationTitle() == null ||
                notification.getNotificationTitle().trim().isEmpty()) {
            return false;
        }

        if (notification.getNotificationMessage() == null ||
                notification.getNotificationMessage().trim().isEmpty()) {
            return false;
        }

        return notificationDAO.addNotification(notification);
    }

    public List<Notification> getNotificationsByUserId(int userId) {

        if (userId <= 0) {
            return null;
        }

        return notificationDAO.getNotificationsByUser(userId);
    }

    public boolean markAsRead(int notificationId) {

        if (notificationId <= 0) {
            return false;
        }

        return notificationDAO.markAsRead(notificationId);
    }
}
