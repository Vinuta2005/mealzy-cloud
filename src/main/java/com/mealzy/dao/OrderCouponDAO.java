package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.OrderCoupon;

public class OrderCouponDAO {

    public boolean addOrderCoupon(OrderCoupon orderCoupon) {

        String sql = "INSERT INTO order_coupons "
                + "(order_id, coupon_id, discount_amount) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderCoupon.getOrderId());
            statement.setInt(2, orderCoupon.getCouponId());
            statement.setBigDecimal(3, orderCoupon.getDiscountAmount());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public OrderCoupon getCouponByOrderId(int orderId) {

        String sql = "SELECT * FROM order_coupons WHERE order_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    OrderCoupon orderCoupon = new OrderCoupon();

                    orderCoupon.setOrderCouponId(
                            result.getInt("order_coupon_id"));
                    orderCoupon.setOrderId(result.getInt("order_id"));
                    orderCoupon.setCouponId(result.getInt("coupon_id"));
                    orderCoupon.setDiscountAmount(
                            result.getBigDecimal("discount_amount"));

                    return orderCoupon;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}
