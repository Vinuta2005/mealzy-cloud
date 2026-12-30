package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.Refund;

public class RefundDAO {

    public boolean addRefund(Refund refund) {

        String sql = "INSERT INTO refunds "
                + "(payment_id, refund_amount, refund_reason, refund_status) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, refund.getPaymentId());
            statement.setBigDecimal(2, refund.getRefundAmount());
            statement.setString(3, refund.getRefundReason());
            statement.setString(4, refund.getRefundStatus());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Refund getRefundById(int refundId) {

        String sql = "SELECT * FROM refunds WHERE refund_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, refundId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Refund refund = new Refund();

                    refund.setRefundId(result.getInt("refund_id"));
                    refund.setPaymentId(result.getInt("payment_id"));
                    refund.setRefundAmount(result.getBigDecimal("refund_amount"));
                    refund.setRefundReason(result.getString("refund_reason"));
                    refund.setRefundStatus(result.getString("refund_status"));
                    refund.setRefundDate(result.getTimestamp("refund_date"));

                    return refund;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public java.util.List<Row> getRefundViews() {
        return DaoUtil.query("SELECT rf.refund_id, rf.refund_amount, rf.refund_reason, "
                + "rf.refund_status, rf.refund_date, p.order_id, p.payment_method, "
                + "u.full_name AS customer_name "
                + "FROM refunds rf JOIN payments p ON p.payment_id = rf.payment_id "
                + "JOIN orders o ON o.order_id = p.order_id "
                + "JOIN users u ON u.user_id = o.user_id "
                + "ORDER BY (rf.refund_status = 'PENDING') DESC, rf.refund_id DESC");
    }

    // Simulated refund: marks refund PROCESSED and payment REFUNDED
    public boolean processRefund(int refundId) {

        return DaoUtil.tx(c -> {

            if (DaoUtil.update(c, "UPDATE refunds SET refund_status = 'PROCESSED' "
                    + "WHERE refund_id = ? AND refund_status = 'PENDING'", refundId) != 1) {
                return false;
            }

            DaoUtil.update(c, "UPDATE payments SET payment_status = 'REFUNDED' "
                    + "WHERE payment_id = (SELECT payment_id FROM refunds "
                    + "WHERE refund_id = ?)", refundId);

            java.util.List<Row> who = DaoUtil.query(c,
                    "SELECT o.user_id, o.order_id, rf.refund_amount FROM refunds rf "
                    + "JOIN payments p ON p.payment_id = rf.payment_id "
                    + "JOIN orders o ON o.order_id = p.order_id "
                    + "WHERE rf.refund_id = ?", refundId);

            if (!who.isEmpty()) {
                NotificationDAO.push(c, who.get(0).i("user_id"), "Refund processed",
                        "Your refund of " + who.get(0).money("refund_amount")
                        + " for order #" + who.get(0).i("order_id")
                        + " has been processed.");
            }
            return true;
        });
    }
}
