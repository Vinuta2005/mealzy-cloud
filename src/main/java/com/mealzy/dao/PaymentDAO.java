package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.Payment;

public class PaymentDAO {

    public boolean addPayment(Payment payment) {

        String sql = "INSERT INTO payments "
                + "(order_id, payment_method, payment_status, amount, transaction_id, paid_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, payment.getOrderId());
            statement.setString(2, payment.getPaymentMethod());
            statement.setString(3, payment.getPaymentStatus());
            statement.setBigDecimal(4, payment.getAmount());
            statement.setString(5, payment.getTransactionId());
            statement.setTimestamp(6, payment.getPaidAt());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Payment getPaymentByOrderId(int orderId) {

        String sql = "SELECT * FROM payments WHERE order_id = ? "
                + "ORDER BY payment_id DESC LIMIT 1";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Payment payment = new Payment();

                    payment.setPaymentId(result.getInt("payment_id"));
                    payment.setOrderId(result.getInt("order_id"));
                    payment.setPaymentMethod(result.getString("payment_method"));
                    payment.setPaymentStatus(result.getString("payment_status"));
                    payment.setAmount(result.getBigDecimal("amount"));
                    payment.setTransactionId(result.getString("transaction_id"));
                    payment.setPaidAt(result.getTimestamp("paid_at"));

                    return payment;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // SIMULATED online payment (no real gateway). success=true marks the
    // payment SUCCESS, otherwise FAILED. Only the order's own customer can pay.
    public boolean simulateOnlinePayment(int orderId, int userId, boolean success) {

        return DaoUtil.tx(c -> {

            java.util.List<Row> rows = DaoUtil.query(c,
                    "SELECT p.payment_id, o.restaurant_id FROM payments p "
                    + "JOIN orders o ON o.order_id = p.order_id "
                    + "WHERE p.order_id = ? AND o.user_id = ? "
                    + "AND p.payment_method = 'ONLINE' AND o.order_status = 'PENDING' "
                    + "AND p.payment_status IN ('PENDING', 'FAILED') FOR UPDATE",
                    orderId, userId);

            if (rows.isEmpty()) {
                return false;
            }

            int paymentId = rows.get(0).i("payment_id");

            if (success) {
                DaoUtil.update(c, "UPDATE payments SET payment_status = 'SUCCESS', "
                        + "transaction_id = ?, paid_at = NOW() WHERE payment_id = ?",
                        "SIM-" + java.util.UUID.randomUUID().toString()
                                .substring(0, 12).toUpperCase(), paymentId);

                NotificationDAO.push(c, userId, "Payment received",
                        "Simulated payment received for order #" + orderId + ".");
                NotificationDAO.pushToOwner(c, rows.get(0).i("restaurant_id"),
                        "New order #" + orderId,
                        "A new paid order has arrived. Please accept or reject it.");
            } else {
                DaoUtil.update(c, "UPDATE payments SET payment_status = 'FAILED' "
                        + "WHERE payment_id = ?", paymentId);
            }
            return true;
        });
    }
}
