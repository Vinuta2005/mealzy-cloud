package com.mealzy.servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Get the current session
        HttpSession session = request.getSession(false);

        Object role=session==null?null:session.getAttribute("roleId");
        // End the session if it exists
        if (session != null) {
            session.invalidate();
        }

        response.sendRedirect(request.getContextPath() + (Integer.valueOf(4).equals(role)?"/admin/login":Integer.valueOf(2).equals(role)?"/owner/login":"/index.jsp"));
    }
}
