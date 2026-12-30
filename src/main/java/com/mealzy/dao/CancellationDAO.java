package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import com.mealzy.DBConnection;
import com.mealzy.model.Cancellation;

public class CancellationDAO {

    public boolean addCancellation(Cancellation cancellation) {

        String sql = "INSERT INTO cancellations "
                + "(order_id, cancelled_by_user_id, cancellation_reason) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, cancellation.getOrderId());

            if (cancellation.getCancelledByUserId() == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, cancellation.getCancelledByUserId());
            }

            statement.setString(3, cancellation.getCancellationReason());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Cancellation getCancellationByOrderId(int orderId) {

        String sql = "SELECT * FROM cancellations WHERE order_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Cancellation cancellation = new Cancellation();

                    cancellation.setCancellationId(
                            result.getInt("cancellation_id"));

                    cancellation.setOrderId(
                            result.getInt("order_id"));

                    int userId = result.getInt("cancelled_by_user_id");

                    if (result.wasNull()) {
                        cancellation.setCancelledByUserId(null);
                    } else {
                        cancellation.setCancelledByUserId(userId);
                    }

                    cancellation.setCancellationReason(
                            result.getString("cancellation_reason"));

                    cancellation.setCancelledAt(
                            result.getTimestamp("cancelled_at"));

                    return cancellation;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}
