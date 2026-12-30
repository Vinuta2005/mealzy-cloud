package com.mealzy.filter;

import java.io.IOException;
import java.util.Set;

import com.mealzy.util.Csrf;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Runs for every request:
//  - UTF-8 encoding
//  - basic security headers
//  - CSRF token check on POST requests of logged-in users
@WebFilter("/*")
public class SecurityFilter implements Filter {

    // Public forms (no logged-in session yet) that need no CSRF token
    private static final Set<String> EXEMPT = Set.of(
            "/login", "/admin/login", "/owner/login", "/customer/login", "/delivery/login", "/register", "/restaurant-register",
            "/delivery-register", "/admin-setup");

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) rq;
        HttpServletResponse response = (HttpServletResponse) rs;

        request.setCharacterEncoding("UTF-8");

        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        String path = request.getServletPath();

        if (!path.startsWith("/css/")) {
            response.setHeader("Cache-Control", "no-store");
        }

        if ("POST".equalsIgnoreCase(request.getMethod())) {

            HttpSession session = request.getSession(false);

            boolean loggedIn = session != null
                    && session.getAttribute("userId") != null;

            if (loggedIn && !EXEMPT.contains(path) && !Csrf.valid(request)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Security token missing or expired. "
                        + "Please go back, refresh the page and try again.");
                return;
            }
        }

        chain.doFilter(rq, rs);
    }
}
