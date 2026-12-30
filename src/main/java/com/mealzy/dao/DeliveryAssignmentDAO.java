package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.DBConnection;
import com.mealzy.model.DeliveryAssignment;

public class DeliveryAssignmentDAO {

    public boolean addAssignment(DeliveryAssignment assignment) {

        String sql = "INSERT INTO delivery_assignments "
                + "(delivery_id, partner_id, assignment_status) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, assignment.getDeliveryId());
            statement.setInt(2, assignment.getPartnerId());
            statement.setString(3, assignment.getAssignmentStatus());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<DeliveryAssignment> getAssignmentsByDeliveryId(int deliveryId) {

        List<DeliveryAssignment> assignments = new ArrayList<>();

        String sql = "SELECT * FROM delivery_assignments WHERE delivery_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, deliveryId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    DeliveryAssignment assignment = new DeliveryAssignment();

                    assignment.setAssignmentId(result.getInt("assignment_id"));
                    assignment.setDeliveryId(result.getInt("delivery_id"));
                    assignment.setPartnerId(result.getInt("partner_id"));
                    assignment.setAssignmentStatus(
                            result.getString("assignment_status"));
                    assignment.setAssignedAt(
                            result.getTimestamp("assigned_at"));
                    assignment.setRespondedAt(
                            result.getTimestamp("responded_at"));

                    assignments.add(assignment);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return assignments;
    }
}
