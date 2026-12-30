package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.model.Restaurant;
import com.mealzy.service.FoodCategoryService;
import com.mealzy.service.FoodItemService;
import com.mealzy.service.RestaurantService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class ManageMenuServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private FoodItemService foodItemService = new FoodItemService();
    private FoodCategoryService foodCategoryService = new FoodCategoryService();
    private RestaurantService restaurantService = new RestaurantService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("userId") == null
                || !Integer.valueOf(2).equals(session.getAttribute("roleId"))) {

            response.sendRedirect("login.jsp");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        Restaurant restaurant =
                restaurantService.getRestaurantByOwnerId(userId);

        if (restaurant == null) {
            response.sendRedirect("restaurant-dashboard.jsp");
            return;
        }

        request.setAttribute("restaurant", restaurant);

        request.setAttribute(
                "foodCategories",
                foodCategoryService.getAllFoodCategories());

        request.setAttribute(
                "foodItems",
                foodItemService.getFoodItemsByRestaurant(
                        restaurant.getRestaurantId()));

        request.getRequestDispatcher("/manage-menu.jsp")
               .forward(request, response);
    }
}
