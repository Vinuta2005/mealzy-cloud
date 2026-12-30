package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.model.User;
import com.mealzy.model.Restaurant;
import com.mealzy.service.RestaurantService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/restaurant-register")
public class RestaurantRegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private RestaurantService restaurantService =
            new RestaurantService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Get owner details
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("ownerEmail");
        String phone = request.getParameter("ownerPhone");
        String password = request.getParameter("password");
        String confirmPassword =
                request.getParameter("confirmPassword");

        // Check passwords
        if (password == null || !password.equals(confirmPassword)) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/restaurant-register.jsp?error=password");
            return;
        }

        // Create User object
        User user = new User();

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);

        // Get restaurant details
        Restaurant restaurant = new Restaurant();

        restaurant.setRestaurantName(
                request.getParameter("restaurantName"));

        restaurant.setDescription(
                request.getParameter("description"));

        restaurant.setPhone(
                request.getParameter("restaurantPhone"));

        restaurant.setEmail(
                request.getParameter("restaurantEmail"));

        restaurant.setAddress(
                request.getParameter("address"));

        restaurant.setCity(
                request.getParameter("city"));

        restaurant.setState(
                request.getParameter("state"));

        restaurant.setPincode(
                request.getParameter("pincode"));

        // Register owner and restaurant
        boolean registered =
                restaurantService.registerRestaurantOwner(
                        user, restaurant);

        if (registered) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/owner/login?success=restaurant");

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/restaurant-register.jsp?error=registration");
        }
    }
}
