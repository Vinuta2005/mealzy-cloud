package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.User;

public class UserDAO {

    // Save a new user AND assign a role in one transaction.
    // Roles: 1 = Customer, 2 = Restaurant Owner,
    //        3 = Delivery Partner, 4 = Admin
    public boolean registerUser(User user, int roleId) {

        String userSql = "INSERT INTO users "
                + "(full_name, email, phone, password) "
                + "VALUES (?, ?, ?, ?)";

        String roleSql = "INSERT INTO user_roles "
                + "(user_id, role_id) VALUES (?, ?)";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return false;
        }

        try (Connection con = connection) {

            con.setAutoCommit(false);

            try {
                int newUserId;

                try (PreparedStatement userStatement =
                        con.prepareStatement(userSql,
                                java.sql.Statement.RETURN_GENERATED_KEYS)) {

                    userStatement.setString(1, user.getFullName());
                    userStatement.setString(2, user.getEmail());
                    userStatement.setString(3, user.getPhone());
                    userStatement.setString(4, user.getPassword());
                    userStatement.executeUpdate();

                    try (ResultSet keys = userStatement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("User ID was not generated.");
                        }
                        newUserId = keys.getInt(1);
                    }
                }

                try (PreparedStatement roleStatement =
                        con.prepareStatement(roleSql)) {
                    roleStatement.setInt(1, newUserId);
                    roleStatement.setInt(2, roleId);
                    roleStatement.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Old method (kept so nothing breaks). Registers a plain user
    // WITHOUT a role. Use registerUser(user, roleId) instead.
    public boolean registerUser(User user) {

        String sql = "INSERT INTO users "
                + "(full_name, email, phone, password) "
                + "VALUES (?, ?, ?, ?)";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            System.out.println("Database connection is unavailable.");
            return false;
        }

        try (Connection con = connection;
             PreparedStatement statement = con.prepareStatement(sql)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPhone());
            statement.setString(4, user.getPassword());

            int rows = statement.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Find a user using their email
    public User getUserByEmail(String email) {

        String sql = "SELECT * FROM users WHERE email = ?";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            System.out.println("Database connection is unavailable.");
            return null;
        }

        try (Connection con = connection;
             PreparedStatement statement = con.prepareStatement(sql)) {

            statement.setString(1, email);

            ResultSet result = statement.executeQuery();

            if (result.next()) {

                User user = new User();

                user.setUserId(result.getInt("user_id"));
                user.setFullName(result.getString("full_name"));
                user.setEmail(result.getString("email"));
                user.setPhone(result.getString("phone"));
                user.setPassword(result.getString("password"));
                user.setAccountStatus(result.getString("account_status"));
                user.setCreatedAt(result.getTimestamp("created_at"));

                return user;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get the role ID of a user
    public int getRoleIdByUserId(int userId) {

        String sql = "SELECT role_id FROM user_roles WHERE user_id = ? ORDER BY role_id DESC LIMIT 1";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return 0;
        }

        try (Connection con = connection;
             PreparedStatement statement = con.prepareStatement(sql)) {

            statement.setInt(1, userId);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return result.getInt("role_id");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // ===== Added for profile, admin and delivery features =====

    public Row getUserRow(int userId) {
        return DaoUtil.one("SELECT user_id, full_name, email, phone, "
                + "account_status, created_at FROM users WHERE user_id = ?", userId);
    }

    public boolean updateProfile(int userId, String fullName, String phone) {
        return DaoUtil.update("UPDATE users SET full_name = ?, phone = ? "
                + "WHERE user_id = ?", fullName, phone, userId) > 0;
    }

    public String getPasswordHash(int userId) {
        Row row = DaoUtil.one("SELECT password FROM users WHERE user_id = ?", userId);
        return row == null ? null : row.s("password");
    }

    public boolean updatePassword(int userId, String hashedPassword) {
        return DaoUtil.update("UPDATE users SET password = ? WHERE user_id = ?",
                hashedPassword, userId) > 0;
    }

    public int countByRole(int roleId) {
        Row row = DaoUtil.one("SELECT COUNT(*) AS c FROM user_roles WHERE role_id = ?", roleId);
        return row == null ? 0 : row.i("c");
    }

    public java.util.List<Row> getAllUsersWithRoles() {
        return DaoUtil.query("SELECT u.user_id, u.full_name, u.email, u.phone, "
                + "u.account_status, u.created_at, ur.role_id "
                + "FROM users u LEFT JOIN user_roles ur ON ur.user_id = u.user_id "
                + "ORDER BY u.user_id DESC");
    }

    // Admins cannot be blocked and nobody can block themselves
    public boolean updateAccountStatus(int userId, int actingAdminId, String status) {
        return DaoUtil.update("UPDATE users SET account_status = ? "
                + "WHERE user_id = ? AND user_id <> ? "
                + "AND NOT EXISTS (SELECT 1 FROM user_roles r "
                + "WHERE r.user_id = users.user_id AND r.role_id = 4)",
                status, userId, actingAdminId) > 0;
    }
}
