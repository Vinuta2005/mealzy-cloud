package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.dao.Row;
import com.mealzy.service.FoodItemService;
import com.mealzy.service.RestaurantService;
import com.mealzy.service.ReviewService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Public pages: restaurant details + menu, and food item details
@WebServlet(urlPatterns = {"/restaurant", "/food-item"})
public class RestaurantServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private RestaurantService restaurantService = new RestaurantService();
    private FoodItemService foodItemService = new FoodItemService();
    private ReviewService reviewService = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = num(request, "id", 0);

        if ("/food-item".equals(request.getServletPath())) {

            Row item = foodItemService.getItemView(id);

            if (item == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Food item not found.");
                return;
            }

            request.setAttribute("item", item);
            view(request, response, "customer/food-item");
            return;
        }

        Row restaurant = restaurantService.getApprovedRestaurantRow(id);

        if (restaurant == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Restaurant not found.");
            return;
        }

        request.setAttribute("restaurant", restaurant);
        request.setAttribute("items", foodItemService.getAvailableItems(id));
        request.setAttribute("reviews", reviewService.getReviewViews(id));
        view(request, response, "customer/restaurant");
    }
}
