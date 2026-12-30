package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.model.Restaurant;
import com.mealzy.service.FoodItemService;
import com.mealzy.service.RestaurantService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AvailabilityFoodItemServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private FoodItemService foodItemService = new FoodItemService();
    private RestaurantService restaurantService = new RestaurantService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("userId") == null
                || !Integer.valueOf(2).equals(session.getAttribute("roleId"))) {

            response.sendRedirect("login.jsp");
            return;
        }

        try {

            int userId = (Integer) session.getAttribute("userId");

            Restaurant restaurant =
                    restaurantService.getRestaurantByOwnerId(userId);

            if (restaurant == null) {
                response.sendRedirect("restaurant-dashboard.jsp");
                return;
            }

            int foodItemId = Integer.parseInt(
                    request.getParameter("foodItemId"));

            boolean available = Boolean.parseBoolean(
                    request.getParameter("available"));

            boolean updated = foodItemService.updateFoodItemAvailability(
                    foodItemId,
                    restaurant.getRestaurantId(),
                    available);

            if (updated) {
                response.sendRedirect("manage-menu?availabilityUpdated=1");
            } else {
                response.sendRedirect("manage-menu?error=1");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("manage-menu?error=1");
        }
    }
}
