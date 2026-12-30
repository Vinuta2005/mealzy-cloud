package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.UserRole;

public class UserRoleDAO {

    // Assign a role to a user
    public boolean assignRole(UserRole userRole) {

        String sql = "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userRole.getUserId());
            statement.setInt(2, userRole.getRoleId());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
