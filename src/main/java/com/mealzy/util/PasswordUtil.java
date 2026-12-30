package com.mealzy.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    // Converts a normal password into a secure hashed password
    public static String hashPassword(String plainPassword) {

        if (plainPassword == null || plainPassword.isEmpty()) {
            return null;
        }

        String hashedPassword = BCrypt.hashpw(
                plainPassword,
                BCrypt.gensalt(12)
        );

        return hashedPassword;
    }

    // Checks whether the entered password matches the stored hash
    public static boolean checkPassword(
            String plainPassword, String hashedPassword) {

        if (plainPassword == null || hashedPassword == null) {
            return false;
        }

        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}
