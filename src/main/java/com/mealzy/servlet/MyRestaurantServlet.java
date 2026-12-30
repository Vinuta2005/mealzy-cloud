package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.model.Restaurant;
import com.mealzy.service.RestaurantService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


public class MyRestaurantServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private RestaurantService restaurantService =
            new RestaurantService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check login
        if (session == null
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        // Check restaurant owner role
        Integer roleId = (Integer) session.getAttribute("roleId");

        if (roleId == null || roleId != 2) {

            response.sendRedirect(
                    request.getContextPath() + "/index.jsp");
            return;
        }

        // Get logged-in owner's ID
        Integer ownerUserId =
                (Integer) session.getAttribute("userId");

        // Fetch restaurant details
        Restaurant restaurant =
                restaurantService.getRestaurantByOwnerId(ownerUserId);

        if (restaurant == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/restaurant-dashboard.jsp?error=notfound");
            return;
        }

        // Send restaurant details to JSP
        request.setAttribute("restaurant", restaurant);

        request.getRequestDispatcher(
                "/my-restaurant.jsp").forward(request, response);
    }
}
