package com.mealzy.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class Csrf {

    private Csrf() {
    }

    public static String token(HttpSession session) {

        Object token = session.getAttribute("csrfToken");

        if (token == null) {
            byte[] bytes = new byte[24];
            new SecureRandom().nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute("csrfToken", token);
        }

        return token.toString();
    }

    public static boolean valid(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return false;
        }

        Object expected = session.getAttribute("csrfToken");
        String given = request.getParameter("csrfToken");

        if (expected == null || given == null) {
            return false;
        }

        return MessageDigest.isEqual(
                expected.toString().getBytes(StandardCharsets.UTF_8),
                given.getBytes(StandardCharsets.UTF_8));
    }
}
