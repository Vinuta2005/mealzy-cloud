package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.Coupon;

public class CouponDAO {

    public boolean addCoupon(Coupon coupon) {

        String sql = "INSERT INTO coupons "
                + "(coupon_code, discount_type, discount_value, "
                + "minimum_order_amount, maximum_discount, "
                + "start_date, expiry_date, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, coupon.getCouponCode());
            statement.setString(2, coupon.getDiscountType());
            statement.setBigDecimal(3, coupon.getDiscountValue());
            statement.setBigDecimal(4, coupon.getMinimumOrderAmount());
            statement.setBigDecimal(5, coupon.getMaximumDiscount());
            statement.setDate(6, coupon.getStartDate());
            statement.setDate(7, coupon.getExpiryDate());
            statement.setBoolean(8, coupon.isActive());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Coupon getCouponByCode(String couponCode) {

        String sql = "SELECT * FROM coupons WHERE coupon_code = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, couponCode);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Coupon coupon = new Coupon();

                    coupon.setCouponId(result.getInt("coupon_id"));
                    coupon.setCouponCode(result.getString("coupon_code"));
                    coupon.setDiscountType(result.getString("discount_type"));
                    coupon.setDiscountValue(result.getBigDecimal("discount_value"));
                    coupon.setMinimumOrderAmount(
                            result.getBigDecimal("minimum_order_amount"));
                    coupon.setMaximumDiscount(
                            result.getBigDecimal("maximum_discount"));
                    coupon.setStartDate(result.getDate("start_date"));
                    coupon.setExpiryDate(result.getDate("expiry_date"));
                    coupon.setActive(result.getBoolean("is_active"));

                    return coupon;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public java.util.List<Row> getAllCoupons() {
        return DaoUtil.query("SELECT * FROM coupons ORDER BY coupon_id DESC");
    }

    public boolean setActive(int couponId, boolean active) {
        return DaoUtil.update("UPDATE coupons SET is_active = ? WHERE coupon_id = ?",
                active, couponId) > 0;
    }
}
