package com.mealzy.service;

import com.mealzy.dao.OrderDAO;
import com.mealzy.model.Order;

public class OrderService {

    private OrderDAO orderDAO = new OrderDAO();

    public boolean createOrder(Order order) {

        if (order == null) {
            return false;
        }

        if (order.getUserId() <= 0) {
            return false;
        }

        if (order.getRestaurantId() <= 0) {
            return false;
        }

        if (order.getAddressId() <= 0) {
            return false;
        }

        if (order.getTotalAmount() == null
                || order.getTotalAmount().doubleValue() <= 0) {
            return false;
        }

        return orderDAO.createOrder(order);
    }

    public Order getOrderById(int orderId) {

        if (orderId <= 0) {
            return null;
        }

        return orderDAO.getOrderById(orderId);
    }

    // ===== Added for customers, owners and admin =====

    private com.mealzy.dao.StatsDAO statsDAO = new com.mealzy.dao.StatsDAO();
    private com.mealzy.dao.PaymentDAO paymentDAO = new com.mealzy.dao.PaymentDAO();

    // Cash orders, or online orders that are already paid
    private static final String VISIBLE =
            "(p.payment_method = 'COD' OR p.payment_status IN ('SUCCESS', 'REFUNDED'))";

    public java.util.List<com.mealzy.dao.Row> getUserOrders(int userId) {
        java.util.List<com.mealzy.dao.Row> orders =
                orderDAO.findViews("o.user_id = ?", userId);
        orderDAO.attachItems(orders);
        return orders;
    }

    // Returns null if the order does not belong to this customer
    public com.mealzy.dao.Row getUserOrder(int orderId, int userId) {
        java.util.List<com.mealzy.dao.Row> orders =
                orderDAO.findViews("o.order_id = ? AND o.user_id = ?", orderId, userId);
        orderDAO.attachItems(orders);
        return orders.isEmpty() ? null : orders.get(0);
    }

    // Restaurant-scoped order filters, including report links.
    public java.util.List<com.mealzy.dao.Row> getOwnerOrders(int restaurantId, String tab) {

        String statuses;

        if ("all".equals(tab)) {
            var all = orderDAO.findViews("o.restaurant_id = ? AND " + VISIBLE, restaurantId);
            orderDAO.attachItems(all);
            return all;
        } else if ("delivered".equals(tab)) {
            statuses = "'DELIVERED'";
        } else if ("cancelled".equals(tab)) {
            statuses = "'CANCELLED'";
        } else if ("active".equals(tab)) {
            statuses = "'ACCEPTED','PREPARING','READY_FOR_PICKUP','PICKED_UP','OUT_FOR_DELIVERY'";
        } else if ("done".equals(tab)) {
            statuses = "'DELIVERED','CANCELLED'";
        } else {
            statuses = "'PENDING'";
        }

        java.util.List<com.mealzy.dao.Row> orders = orderDAO.findViews(
                "o.restaurant_id = ? AND o.order_status IN (" + statuses + ") AND "
                + VISIBLE, restaurantId);
        orderDAO.attachItems(orders);
        return orders;
    }

    public java.util.List<com.mealzy.dao.Row> getAdminOrders(String status) {

        java.util.List<com.mealzy.dao.Row> orders;

        if (status != null && !status.isEmpty()) {
            orders = orderDAO.findViews("o.order_status = ?", status);
        } else {
            orders = orderDAO.findViews("");
        }

        orderDAO.attachItems(orders);
        return orders;
    }

    // action: accept, preparing, ready, reject
    public com.mealzy.util.Result ownerAction(int restaurantId, int ownerUserId,
                                              int orderId, String action, String reason) {

        boolean done;

        switch (action) {
            case "accept":
                done = orderDAO.transition(orderId, restaurantId, "PENDING", "ACCEPTED",
                        "The restaurant has accepted your order.");
                break;
            case "preparing":
                done = orderDAO.transition(orderId, restaurantId, "ACCEPTED", "PREPARING",
                        "Your food is being prepared.");
                break;
            case "ready":
                done = orderDAO.transition(orderId, restaurantId, "PREPARING",
                        "READY_FOR_PICKUP",
                        "Your order is ready and waiting for a delivery partner.");
                break;
            case "reject":
                done = orderDAO.cancel(orderId, 0, restaurantId, ownerUserId,
                        cleanReason(reason, "Rejected by the restaurant"),
                        new String[] {"PENDING"});
                break;
            default:
                return com.mealzy.util.Result.fail("Unknown action.");
        }

        return done
                ? com.mealzy.util.Result.ok("Order #" + orderId + " updated.")
                : com.mealzy.util.Result.fail("This order could not be updated. "
                        + "Its status may have changed. Please refresh.");
    }

    public com.mealzy.util.Result cancelByCustomer(int userId, int orderId, String reason) {

        boolean done = orderDAO.cancel(orderId, userId, 0, userId,
                cleanReason(reason, "Cancelled by customer"),
                new String[] {"PENDING"});

        return done
                ? com.mealzy.util.Result.ok("Your order was cancelled.")
                : com.mealzy.util.Result.fail("This order can no longer be cancelled.");
    }

    public com.mealzy.util.Result cancelByAdmin(int adminId, int orderId, String reason) {

        boolean done = orderDAO.cancel(orderId, 0, 0, adminId,
                cleanReason(reason, "Cancelled by Mealzy support"),
                new String[] {"PENDING", "ACCEPTED", "PREPARING"});

        return done
                ? com.mealzy.util.Result.ok("Order #" + orderId + " cancelled.")
                : com.mealzy.util.Result.fail("This order can no longer be cancelled.");
    }

    public com.mealzy.util.Result payOnline(int userId, int orderId, boolean success) {

        if (!paymentDAO.simulateOnlinePayment(orderId, userId, success)) {
            return com.mealzy.util.Result.fail("This payment cannot be processed.");
        }

        return success
                ? com.mealzy.util.Result.ok("Payment successful (simulated). Your order was sent to the restaurant.")
                : com.mealzy.util.Result.fail("Payment failed (simulated). You can try again.");
    }

    public com.mealzy.dao.Row ownerStats(int restaurantId) {
        return statsDAO.ownerStats(restaurantId);
    }

    public java.util.List<com.mealzy.dao.Row> topItems(int restaurantId) {
        return statsDAO.topItems(restaurantId);
    }

    private String cleanReason(String reason, String fallback) {
        String r = reason == null ? "" : reason.trim();
        if (r.isEmpty()) {
            return fallback;
        }
        return r.length() > 200 ? r.substring(0, 200) : r;
    }
}
