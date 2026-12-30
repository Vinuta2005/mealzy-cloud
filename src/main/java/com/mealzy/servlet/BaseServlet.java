package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.util.Result;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Parent of the new servlets. Handles login/role checks and gives
// small helper methods. Existing servlets are not changed to use it.
public abstract class BaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // 0 = public page, -1 = any logged-in user, 1..4 = that role only
    protected int requiredRole() {
        return 0;
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        int need = requiredRole();

        if (need != 0) {

            Integer userId = session == null ? null
                    : (Integer) session.getAttribute("userId");
            Integer roleId = session == null ? null
                    : (Integer) session.getAttribute("roleId");

            if (userId == null) {
                response.sendRedirect(request.getContextPath() + switch(need){
                    case 4 -> "/admin/login";
                    case 3 -> "/delivery/login";
                    case 2 -> "/owner/login";
                    case 1 -> "/customer/login";
                    default -> "/login.jsp";
                });
                return;
            }

            if (need > 0 && !Integer.valueOf(need).equals(roleId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "You do not have permission to open this page.");
                return;
            }
        }

        // Show a message that was saved before a redirect (flash message)
        if (session != null && session.getAttribute("flash") != null) {
            request.setAttribute("flash", session.getAttribute("flash"));
            request.setAttribute("flashType", session.getAttribute("flashType"));
            session.removeAttribute("flash");
            session.removeAttribute("flashType");
        }

        super.service(request, response);
    }

    protected int uid(HttpServletRequest request) {
        return (Integer) request.getSession().getAttribute("userId");
    }

    protected void flash(HttpServletRequest request, boolean ok, String message) {
        HttpSession session = request.getSession();
        session.setAttribute("flash", message);
        session.setAttribute("flashType", ok ? "ok" : "err");
    }

    protected void flash(HttpServletRequest request, Result result) {
        flash(request, result.success, result.message);
    }

    protected void go(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    protected void view(HttpServletRequest request, HttpServletResponse response, String name)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + name + ".jsp")
               .forward(request, response);
    }

    protected int num(HttpServletRequest request, String name, int defaultValue) {
        try {
            return Integer.parseInt(request.getParameter(name).trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    protected String str(HttpServletRequest request, String name) {
        String v = request.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
