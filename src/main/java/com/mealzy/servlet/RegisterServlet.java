package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.model.User;
import com.mealzy.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Get registration details from the form
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirmPassword =
                request.getParameter("confirmPassword");

        // Check whether both passwords match
        if (password == null || !password.equals(confirmPassword)) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/register.jsp?error=password"
            );

            return;
        }

        // Create User object
        User user = new User();

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);

        // Register user using UserService
        boolean registered = userService.registerUser(user);

        if (registered) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/customer/login?success=registered"
            );

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/register.jsp?error=registration"
            );
        }
    }
}
