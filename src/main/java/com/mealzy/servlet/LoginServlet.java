package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.model.User;
import com.mealzy.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet({"/login","/admin/login","/owner/login","/customer/login","/delivery/login"})
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req,HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("entry",req.getServletPath());
        req.getRequestDispatcher("/login.jsp").forward(req,res);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String entry=request.getServletPath();
        String page=request.getContextPath()+entry;
        int expected=switch(entry) {
            case "/admin/login" -> 4;
            case "/owner/login" -> 2;
            case "/customer/login" -> 1;
            case "/delivery/login" -> 3;
            default -> 1;
        };
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Verify login details
        User user = userService.loginUser(email, password);

        if (user != null) {

            // Check account status
            if (!"ACTIVE".equalsIgnoreCase(user.getAccountStatus())) {
                response.sendRedirect(
                        page + "?error=inactive");
                return;
            }

            // Get user's role
            int roleId = userService.getUserRole(user.getUserId());

            if(expected!=0 && roleId!=expected){
                response.sendRedirect(page+"?error=wrongRole");
                return;
            }
            // Discard any old session, then create a fresh one
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = request.getSession(true);

            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getFullName());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("roleId", roleId);

            // Redirect according to role
            if (roleId == 1) {

                // Customer
                response.sendRedirect(
                        request.getContextPath() + "/index.jsp");

            } else if (roleId == 2) {

                // Restaurant Owner
                response.sendRedirect(
                        request.getContextPath()
                        + "/owner/dashboard");

            } else if (roleId == 3) {

                // Delivery Partner
                response.sendRedirect(
                        request.getContextPath()
                        + "/delivery/dashboard");

            } else if (roleId == 4) {

                // Admin
                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/dashboard");

            } else {

                // Unknown role
                session.invalidate();

                response.sendRedirect(
                        page + "?error=role");
            }

        } else {

            response.sendRedirect(
                    page + "?error=invalid");
        }
    }
}
