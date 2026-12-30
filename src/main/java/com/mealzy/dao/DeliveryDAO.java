package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.Delivery;

public class DeliveryDAO {

    public boolean createDelivery(Delivery delivery) {

        String sql = "INSERT INTO deliveries "
                + "(order_id, delivery_status) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, delivery.getOrderId());
            statement.setString(2, delivery.getDeliveryStatus());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Delivery getDeliveryByOrderId(int orderId) {

        String sql = "SELECT * FROM deliveries WHERE order_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Delivery delivery = new Delivery();

                    delivery.setDeliveryId(result.getInt("delivery_id"));
                    delivery.setOrderId(result.getInt("order_id"));
                    delivery.setDeliveryStatus(
                            result.getString("delivery_status"));
                    delivery.setPickupTime(
                            result.getTimestamp("pickup_time"));
                    delivery.setDeliveredTime(
                            result.getTimestamp("delivered_time"));

                    return delivery;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ===== Added for delivery partners =====

    // A partner takes a waiting delivery. Only one partner can win it.
    public boolean claim(int deliveryId, int partnerId) {
        return assign(deliveryId,partnerId,0,0);
    }

    private static final String ELIGIBLE = " FROM delivery_partners dp JOIN users u ON u.user_id=dp.user_id "
        + "JOIN restaurants r ON r.city=dp.current_city WHERE r.restaurant_id=? AND r.approval_status='APPROVED' "
        + "AND u.account_status='ACTIVE' AND dp.availability_status='AVAILABLE' ";

    public java.util.List<Row> availableFor(int restaurantId){
        return DaoUtil.query("SELECT dp.partner_id,u.full_name,dp.vehicle_type,dp.current_city"+ELIGIBLE+"ORDER BY u.full_name",restaurantId);
    }

    public boolean assignReady(int restaurantId,int orderId,int partnerId){
        return restaurantId>0 && orderId>0 && partnerId>0 && assign(0,partnerId,restaurantId,orderId);
    }

    private boolean assign(int sourceId,int partnerId,int restaurantId,int orderId) {

        return DaoUtil.tx(c -> {

            int deliveryId=sourceId;
            if(restaurantId>0){
                if(DaoUtil.query(c,"SELECT dp.partner_id"+ELIGIBLE+"AND dp.partner_id=? FOR UPDATE",restaurantId,partnerId).size()!=1)return false;
                var ready=DaoUtil.query(c,"SELECT d.delivery_id FROM orders o JOIN deliveries d ON d.order_id=o.order_id "
                    +"WHERE o.restaurant_id=? AND o.order_id=? AND o.order_status='READY_FOR_PICKUP' AND d.delivery_status='WAITING' FOR UPDATE",restaurantId,orderId);
                if(ready.size()!=1)return false;
                deliveryId=ready.get(0).i("delivery_id");
            }
            if (DaoUtil.update(c, "UPDATE delivery_partners SET availability_status = 'BUSY' "
                    + "WHERE partner_id = ? AND availability_status = 'AVAILABLE'",
                    partnerId) != 1) {
                return false;
            }

            if (DaoUtil.update(c, "UPDATE deliveries SET delivery_status = 'ASSIGNED' "
                    + "WHERE delivery_id = ? AND delivery_status = 'WAITING'",
                    deliveryId) != 1) {
                return false;
            }

            DaoUtil.insert(c, "INSERT INTO delivery_assignments (delivery_id, partner_id, "
                    + "assignment_status, responded_at) VALUES (?, ?, 'ACCEPTED', NOW())",
                    deliveryId, partnerId);

            java.util.List<Row> info = DaoUtil.query(c,
                    "SELECT o.order_id, o.user_id, u.full_name,dp.user_id AS rider_uid FROM deliveries d "
                    + "JOIN orders o ON o.order_id = d.order_id "
                    + "JOIN delivery_partners dp ON dp.partner_id = ? "
                    + "JOIN users u ON u.user_id = dp.user_id "
                    + "WHERE d.delivery_id = ?", partnerId, deliveryId);

            if(restaurantId>0)NotificationDAO.push(c,info.get(0).i("rider_uid"),"New pickup","Order #"+orderId+" is ready for pickup.");
            NotificationDAO.push(c, info.get(0).i("user_id"), "Delivery partner assigned",
                    info.get(0).s("full_name") + " will deliver your order #"
                    + info.get(0).i("order_id") + ".");
            return true;
        });
    }

    // Moves the partner's delivery one step:
    // ASSIGNED -> PICKED_UP -> OUT_FOR_DELIVERY -> DELIVERED
    public boolean advance(int deliveryId, int partnerId) {

        return DaoUtil.tx(c -> {

            java.util.List<Row> rows = DaoUtil.query(c,
                    "SELECT d.delivery_status, d.order_id, o.user_id FROM deliveries d "
                    + "JOIN delivery_assignments da ON da.delivery_id = d.delivery_id "
                    + "AND da.partner_id = ? AND da.assignment_status = 'ACCEPTED' "
                    + "JOIN orders o ON o.order_id = d.order_id "
                    + "WHERE d.delivery_id = ? FOR UPDATE", partnerId, deliveryId);

            if (rows.isEmpty()) {
                return false;
            }

            String status = rows.get(0).s("delivery_status");
            int orderId = rows.get(0).i("order_id");
            int customerId = rows.get(0).i("user_id");

            String next;
            String orderFrom;
            String message;

            if ("ASSIGNED".equals(status)) {
                next = "PICKED_UP";
                orderFrom = "READY_FOR_PICKUP";
                message = "Your order has been picked up from the restaurant.";
            } else if ("PICKED_UP".equals(status)) {
                next = "OUT_FOR_DELIVERY";
                orderFrom = "PICKED_UP";
                message = "Your order is out for delivery.";
            } else if ("OUT_FOR_DELIVERY".equals(status)) {
                next = "DELIVERED";
                orderFrom = "OUT_FOR_DELIVERY";
                message = "Your order has been delivered. Enjoy your meal!";
            } else {
                return false;
            }

            String extra = "PICKED_UP".equals(next) ? ", pickup_time = NOW()"
                    : "DELIVERED".equals(next) ? ", delivered_time = NOW()" : "";

            DaoUtil.update(c, "UPDATE deliveries SET delivery_status = ?" + extra
                    + " WHERE delivery_id = ?", next, deliveryId);

            if (DaoUtil.update(c, "UPDATE orders SET order_status = ? "
                    + "WHERE order_id = ? AND order_status = ?",
                    next, orderId, orderFrom) != 1) {
                return false;
            }

            if ("DELIVERED".equals(next)) {
                DaoUtil.update(c, "UPDATE delivery_assignments "
                        + "SET assignment_status = 'COMPLETED' "
                        + "WHERE delivery_id = ? AND partner_id = ?", deliveryId, partnerId);

                DaoUtil.update(c, "UPDATE delivery_partners "
                        + "SET availability_status = 'AVAILABLE' WHERE partner_id = ?",
                        partnerId);

                // Cash on delivery: cash is collected when delivered
                DaoUtil.update(c, "UPDATE payments SET payment_status = 'SUCCESS', "
                        + "paid_at = NOW(), transaction_id = CONCAT('COD-', order_id) "
                        + "WHERE order_id = ? AND payment_method = 'COD' "
                        + "AND payment_status = 'PENDING'", orderId);
            }

            NotificationDAO.push(c, customerId, "Order #" + orderId + " update", message);
            return true;
        });
    }
}
