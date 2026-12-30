package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.DeliveryPartner;
import com.mealzy.model.User;

public class DeliveryPartnerDAO {

    // Register a new delivery partner
    public boolean addDeliveryPartner(DeliveryPartner partner) {

        String sql = "INSERT INTO delivery_partners "
                + "(user_id, vehicle_type, vehicle_number, current_city) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, partner.getUserId());
            statement.setString(2, partner.getVehicleType());
            statement.setString(3, partner.getVehicleNumber());
            statement.setString(4, partner.getCurrentCity());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== Added for delivery partner registration and dashboard =====

    // Creates the user account (role 3) and the partner record together
    public boolean registerPartner(User user, DeliveryPartner partner) {

        return DaoUtil.tx(c -> {

            int userId = DaoUtil.insert(c, "INSERT INTO users "
                    + "(full_name, email, phone, password) VALUES (?, ?, ?, ?)",
                    user.getFullName(), user.getEmail(), user.getPhone(),
                    user.getPassword());

            DaoUtil.update(c, "INSERT INTO user_roles (user_id, role_id) VALUES (?, 3)",
                    userId);

            DaoUtil.update(c, "INSERT INTO delivery_partners "
                    + "(user_id, vehicle_type, vehicle_number, current_city) "
                    + "VALUES (?, ?, ?, ?)", userId, partner.getVehicleType(),
                    partner.getVehicleNumber(), partner.getCurrentCity());
            return true;
        });
    }

    public Row getByUserId(int userId) {
        return DaoUtil.one("SELECT dp.*, u.full_name, u.phone FROM delivery_partners dp "
                + "JOIN users u ON u.user_id = dp.user_id WHERE dp.user_id = ?", userId);
    }

    // Only switches between AVAILABLE and OFFLINE (not while BUSY)
    public boolean setAvailability(int partnerId, String status) {
        return DaoUtil.update("UPDATE delivery_partners SET availability_status = ? "
                + "WHERE partner_id = ? AND availability_status IN ('AVAILABLE', 'OFFLINE')",
                status, partnerId) > 0;
    }
}
