package com.mealzy.servlet;

import java.io.IOException;
import java.util.List;

import com.mealzy.dao.NotificationDAO;
import com.mealzy.model.Notification;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Notification list for any logged-in user. Opening it marks all as read.
@WebServlet("/notifications")
public class NotificationServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected int requiredRole() {
        return -1;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int userId = uid(request);

        List<Notification> list = notificationDAO.getNotificationsByUser(userId);
        request.setAttribute("notifications", list);

        notificationDAO.markAllRead(userId);

        view(request, response, "notifications");
    }
}
