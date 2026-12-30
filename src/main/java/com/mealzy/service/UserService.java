package com.mealzy.service;

import com.mealzy.dao.Row;
import com.mealzy.dao.UserDAO;
import com.mealzy.model.User;
import com.mealzy.util.Constants;
import com.mealzy.util.PasswordUtil;
import com.mealzy.util.Result;
import com.mealzy.util.Valid;

public class UserService {

    private UserDAO userDAO = new UserDAO();

    // Register a new CUSTOMER
    public boolean registerUser(User user) {
        return registerUser(user, Constants.ROLE_CUSTOMER);
    }

    // Register a user with the given role (1 customer ... 4 admin)
    public boolean registerUser(User user, int roleId) {

        if (user == null) {
            return false;
        }

        if (!Valid.text(user.getFullName(), 2, 100)
                || !Valid.email(user.getEmail())
                || !Valid.phone(user.getPhone())
                || !Valid.password(user.getPassword())) {
            return false;
        }

        String hashedPassword = PasswordUtil.hashPassword(user.getPassword());

        if (hashedPassword == null) {
            return false;
        }

        user.setFullName(user.getFullName().trim());
        user.setEmail(user.getEmail().trim());
        user.setPhone(user.getPhone().trim());
        user.setPassword(hashedPassword);

        return userDAO.registerUser(user, roleId);
    }

    // Login an existing user
    public User loginUser(String email, String password) {

        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        if (password == null || password.isEmpty()) {
            return null;
        }

        User user = userDAO.getUserByEmail(email.trim());

        if (user == null) {
            return null;
        }

        if (PasswordUtil.checkPassword(password, user.getPassword())) {
            return user;
        }

        return null;
    }

    // Get user role
    public int getUserRole(int userId) {
        return userDAO.getRoleIdByUserId(userId);
    }

    public Row getProfile(int userId) {
        return userDAO.getUserRow(userId);
    }

    public Result updateProfile(int userId, String fullName, String phone) {

        if (!Valid.text(fullName, 2, 100)) {
            return Result.fail("Please enter your full name (2 to 100 characters).");
        }
        if (!Valid.phone(phone)) {
            return Result.fail("Please enter a valid 10-digit Indian phone number.");
        }

        if (userDAO.updateProfile(userId, fullName.trim(), phone.trim())) {
            return Result.ok("Profile updated.");
        }
        return Result.fail("Could not update profile. The phone number may already be used.");
    }

    public Result changePassword(int userId, String oldPassword,
                                 String newPassword, String confirm) {

        if (!Valid.password(newPassword)) {
            return Result.fail("New password must be 8 to 72 characters.");
        }
        if (!newPassword.equals(confirm)) {
            return Result.fail("New passwords do not match.");
        }

        String current = userDAO.getPasswordHash(userId);

        if (current == null || !PasswordUtil.checkPassword(oldPassword, current)) {
            return Result.fail("Your current password is not correct.");
        }

        userDAO.updatePassword(userId, PasswordUtil.hashPassword(newPassword));
        return Result.ok("Password changed.");
    }

    public boolean adminExists() {
        return userDAO.countByRole(Constants.ROLE_ADMIN) > 0;
    }
}
