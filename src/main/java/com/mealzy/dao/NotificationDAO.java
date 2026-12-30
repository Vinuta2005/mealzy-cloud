package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.DBConnection;
import com.mealzy.model.Notification;

public class NotificationDAO {

    public boolean addNotification(Notification notification) {

        String sql = "INSERT INTO notifications "
                + "(user_id, notification_title, notification_message, is_read) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, notification.getUserId());
            statement.setString(2, notification.getNotificationTitle());
            statement.setString(3, notification.getNotificationMessage());
            statement.setBoolean(4, notification.isRead());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Notification> getNotificationsByUser(int userId) {

        List<Notification> notifications = new ArrayList<>();

        String sql = "SELECT * FROM notifications WHERE user_id = ? "
                + "ORDER BY created_at DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Notification notification = new Notification();

                    notification.setNotificationId(
                            result.getInt("notification_id"));
                    notification.setUserId(result.getInt("user_id"));
                    notification.setNotificationTitle(
                            result.getString("notification_title"));
                    notification.setNotificationMessage(
                            result.getString("notification_message"));
                    notification.setRead(result.getBoolean("is_read"));
                    notification.setCreatedAt(
                            result.getTimestamp("created_at"));

                    notifications.add(notification);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return notifications;
    }

    public boolean markAsRead(int notificationId) {

        String sql = "UPDATE notifications SET is_read = TRUE "
                + "WHERE notification_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, notificationId);

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== Added for notification badge and use inside transactions =====

    public int countUnread(int userId) {
        Row row = DaoUtil.one("SELECT COUNT(*) AS n FROM notifications "
                + "WHERE user_id = ? AND is_read = 0", userId);
        return row == null ? 0 : row.i("n");
    }

    public void markAllRead(int userId) {
        DaoUtil.update("UPDATE notifications SET is_read = 1 WHERE user_id = ?", userId);
    }

    // Used inside a transaction
    public static void push(java.sql.Connection c, int userId, String title,
                            String message) throws SQLException {
        DaoUtil.insert(c, "INSERT INTO notifications "
                + "(user_id, notification_title, notification_message) VALUES (?, ?, ?)",
                userId, title, message);
    }

    public static void pushToOwner(java.sql.Connection c, int restaurantId,
                                   String title, String message) throws SQLException {
        java.util.List<Row> owner = DaoUtil.query(c,
                "SELECT owner_user_id FROM restaurants WHERE restaurant_id = ?",
                restaurantId);
        if (!owner.isEmpty()) {
            push(c, owner.get(0).i("owner_user_id"), title, message);
        }
    }
}
