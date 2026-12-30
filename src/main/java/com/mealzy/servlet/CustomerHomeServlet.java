package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.service.FoodCategoryService;
import com.mealzy.service.RestaurantService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Mapped to /home in web.xml.
// Loads approved restaurants (optional search / category filter)
// and food categories, then shows index.jsp
public class CustomerHomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private RestaurantService restaurantService = new RestaurantService();
    private FoodCategoryService foodCategoryService = new FoodCategoryService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String q = request.getParameter("q");
        q = q == null ? "" : q.trim();

        int category = 0;

        try {
            category = Integer.parseInt(request.getParameter("category"));
        } catch (NumberFormatException e) {
            category = 0;
        }

        request.setAttribute("restaurants",
                restaurantService.searchApproved(q, category));
        request.setAttribute("foodCategories",
                foodCategoryService.getAllFoodCategories());
        request.setAttribute("q", q);
        request.setAttribute("selectedCategory", category);

        request.getRequestDispatcher("/index.jsp")
               .forward(request, response);
    }
}
