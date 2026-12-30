package com.mealzy.servlet;

import java.io.IOException;
import java.math.BigDecimal;

import com.mealzy.model.FoodItem;
import com.mealzy.model.Restaurant;

import com.mealzy.service.FoodItemService;
import com.mealzy.service.RestaurantService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class FoodItemServlet extends HttpServlet {

    private static final long serialVersionUID = -2429026132818073516L;

    private FoodItemService foodItemService = new FoodItemService();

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

            // Get the restaurant belonging to this owner
            RestaurantService restaurantService = new RestaurantService();

            Restaurant restaurant =
                    restaurantService.getRestaurantByOwnerId(userId);

            if (restaurant == null) {
                response.sendRedirect("restaurant-dashboard.jsp");
                return;
            }

            FoodItem item = new FoodItem();

            item.setRestaurantId(restaurant.getRestaurantId());

            item.setFoodCategoryId(
                    Integer.parseInt(request.getParameter("foodCategoryId")));

            item.setItemName(request.getParameter("itemName"));
            item.setDescription(request.getParameter("description"));

            item.setPrice(new BigDecimal(request.getParameter("price")));

            try {
                item.setImageUrl(MenuPhotoServlet.image(request));
            } catch (IOException | ServletException | RuntimeException invalid) {
                response.sendRedirect("manage-menu?photoError=1");
                return;
            }

            boolean added = foodItemService.addFoodItem(item);

            if (added) {
                response.sendRedirect("manage-menu?success=1");
            } else {
                response.sendRedirect("manage-menu?error=1");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("manage-menu?error=1");
        }
    }
}
