package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.model.User;
import com.mealzy.service.UserService;
import com.mealzy.util.Constants;
import com.mealzy.util.Valid;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// One-time page to create the FIRST admin account.
// It switches itself off as soon as an admin exists.
@WebServlet("/admin-setup")
public class AdminSetupServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!"true".equals(System.getenv("MEALZY_ALLOW_FIRST_ADMIN"))
                || !java.net.InetAddress.getByName(request.getRemoteAddr()).isLoopbackAddress()
                || userService.adminExists()) {
            go(request, response, "/login.jsp");
            return;
        }

        view(request, response, "admin/setup");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!"true".equals(System.getenv("MEALZY_ALLOW_FIRST_ADMIN"))
                || !java.net.InetAddress.getByName(request.getRemoteAddr()).isLoopbackAddress()
                || userService.adminExists()) {
            go(request, response, "/login.jsp");
            return;
        }

        String password = request.getParameter("password");

        if (password == null || !password.equals(request.getParameter("confirmPassword"))) {
            flash(request, false, "Passwords do not match.");
            go(request, response, "/admin-setup");
            return;
        }

        if (!Valid.password(password)) {
            flash(request, false, "Password must be 8 to 72 characters.");
            go(request, response, "/admin-setup");
            return;
        }

        User admin = new User();
        admin.setFullName(str(request, "fullName"));
        admin.setEmail(str(request, "email"));
        admin.setPhone(str(request, "phone"));
        admin.setPassword(password);

        if (userService.registerUser(admin, Constants.ROLE_ADMIN)) {
            go(request, response, "/admin/login?success=admin");
        } else {
            flash(request, false, "Could not create the admin. Check name, email and phone.");
            go(request, response, "/admin-setup");
        }
    }
}
