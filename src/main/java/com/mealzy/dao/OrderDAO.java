package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.Order;

public class OrderDAO {

    public boolean createOrder(Order order) {

        String sql = "INSERT INTO orders "
                + "(user_id, restaurant_id, address_id, total_amount, "
                + "order_status, special_instructions) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, order.getUserId());
            statement.setInt(2, order.getRestaurantId());
            statement.setInt(3, order.getAddressId());
            statement.setBigDecimal(4, order.getTotalAmount());
            statement.setString(5, order.getOrderStatus());
            statement.setString(6, order.getSpecialInstructions());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Order getOrderById(int orderId) {

        String sql = "SELECT * FROM orders WHERE order_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Order order = new Order();

                    order.setOrderId(result.getInt("order_id"));
                    order.setUserId(result.getInt("user_id"));
                    order.setRestaurantId(result.getInt("restaurant_id"));
                    order.setAddressId(result.getInt("address_id"));
                    order.setTotalAmount(result.getBigDecimal("total_amount"));
                    order.setOrderStatus(result.getString("order_status"));
                    order.setSpecialInstructions(
                            result.getString("special_instructions"));
                    order.setPlacedAt(result.getTimestamp("placed_at"));

                    return order;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ===== Added for checkout, order lists, status changes and cancellation =====

    // One big joined query used for every order screen (customer, owner,
    // delivery partner, admin). Pages read the values with Row.
    private static final String VIEW_SQL =
            "SELECT o.order_id, o.user_id, o.restaurant_id, o.address_id, "
            + "o.total_amount, o.order_status, o.special_instructions, o.placed_at, "
            + "r.restaurant_name, r.phone AS restaurant_phone, "
            + "r.address AS restaurant_address, r.city AS restaurant_city, "
            + "cu.full_name AS customer_name, cu.phone AS customer_phone, "
            + "CONCAT_WS(', ', NULLIF(a.house_no, ''), NULLIF(a.street, ''), "
            + "NULLIF(a.landmark, ''), a.city, a.state, a.pincode) AS address_text, "
            + "p.payment_id, p.payment_method, p.payment_status, "
            + "oc.discount_amount, d.delivery_id, d.delivery_status, "
            + "pu.full_name AS partner_name, pu.phone AS partner_phone, "
            + "CONCAT_WS(' ', dp.vehicle_type, dp.vehicle_number) AS vehicle, "
            + "ca.cancellation_reason, "
            + "(SELECT COUNT(*) FROM reviews rv WHERE rv.order_id = o.order_id) AS reviewed "
            + "FROM orders o "
            + "JOIN restaurants r ON r.restaurant_id = o.restaurant_id "
            + "JOIN users cu ON cu.user_id = o.user_id "
            + "JOIN user_addresses a ON a.address_id = o.address_id "
            + "LEFT JOIN payments p ON p.order_id = o.order_id "
            + "LEFT JOIN order_coupons oc ON oc.order_id = o.order_id "
            + "LEFT JOIN deliveries d ON d.order_id = o.order_id "
            + "LEFT JOIN delivery_assignments da ON da.delivery_id = d.delivery_id "
            + "AND da.assignment_status IN ('ACCEPTED', 'COMPLETED') "
            + "LEFT JOIN delivery_partners dp ON dp.partner_id = da.partner_id "
            + "LEFT JOIN users pu ON pu.user_id = dp.user_id "
            + "LEFT JOIN cancellations ca ON ca.order_id = o.order_id";

    // where = SQL condition using ? marks (written in code, never from the user)
    public java.util.List<Row> findViews(String where, Object... params) {
        String sql = VIEW_SQL
                + (where == null || where.isEmpty() ? "" : " WHERE " + where)
                + " ORDER BY o.order_id DESC";
        return DaoUtil.query(sql, params);
    }

    // Adds an "items" list (rows of order_items) to each order row
    public void attachItems(java.util.List<Row> orders) {

        if (orders.isEmpty()) {
            return;
        }

        StringBuilder marks = new StringBuilder();
        Object[] ids = new Object[orders.size()];

        for (int i = 0; i < orders.size(); i++) {
            marks.append(i == 0 ? "?" : ",?");
            ids[i] = orders.get(i).get("order_id");
        }

        java.util.List<Row> items = DaoUtil.query(
                "SELECT * FROM order_items WHERE order_id IN (" + marks
                + ") ORDER BY order_item_id", ids);

        java.util.Map<Integer, java.util.List<Row>> byOrder = new java.util.HashMap<>();

        for (Row item : items) {
            byOrder.computeIfAbsent(item.i("order_id"),
                    k -> new java.util.ArrayList<>()).add(item);
        }

        for (Row order : orders) {
            java.util.List<Row> list = byOrder.get(order.i("order_id"));
            order.put("items", list == null ? new java.util.ArrayList<Row>() : list);
        }
    }

    // Creates the order, its items, coupon use and payment record in ONE
    // transaction and closes the cart. Returns the new order id (0 = failed).
    public int placeOrder(int userId, int restaurantId, int addressId, int cartId,
                          java.util.List<Row> lines, java.math.BigDecimal total,
                          String instructions, Integer couponId,
                          java.math.BigDecimal discount, String method) {

        final int[] orderIdHolder = {0};

        DaoUtil.tx(c -> {

            // Closing the cart first stops double submission
            if (DaoUtil.update(c, "UPDATE carts SET cart_status = 'CHECKED_OUT' "
                    + "WHERE cart_id = ? AND user_id = ? AND cart_status = 'ACTIVE'",
                    cartId, userId) != 1) {
                return false;
            }

            int orderId = DaoUtil.insert(c, "INSERT INTO orders (user_id, restaurant_id, "
                    + "address_id, total_amount, order_status, special_instructions) "
                    + "VALUES (?, ?, ?, ?, 'PENDING', ?)",
                    userId, restaurantId, addressId, total, instructions);

            for (Row line : lines) {
                java.math.BigDecimal price = line.d("price");
                int qty = line.i("quantity");
                DaoUtil.insert(c, "INSERT INTO order_items (order_id, food_item_id, "
                        + "item_name, quantity, price, subtotal) VALUES (?, ?, ?, ?, ?, ?)",
                        orderId, line.i("food_item_id"), line.s("item_name"), qty, price,
                        price.multiply(java.math.BigDecimal.valueOf(qty)));
            }

            if (couponId != null && discount.signum() > 0) {
                DaoUtil.insert(c, "INSERT INTO order_coupons (order_id, coupon_id, "
                        + "discount_amount) VALUES (?, ?, ?)", orderId, couponId, discount);
            }

            DaoUtil.insert(c, "INSERT INTO payments (order_id, payment_method, "
                    + "payment_status, amount) VALUES (?, ?, 'PENDING', ?)",
                    orderId, method, total);

            NotificationDAO.push(c, userId, "Order placed",
                    "Your order #" + orderId + " has been placed.");

            // Cash orders go to the restaurant now; online orders after payment
            if ("COD".equals(method)) {
                NotificationDAO.pushToOwner(c, restaurantId, "New order #" + orderId,
                        "A new order has arrived. Please accept or reject it.");
            }

            orderIdHolder[0] = orderId;
            return true;
        });

        return orderIdHolder[0];
    }

    // Restaurant owner moves an order from one status to the next.
    // Moving to READY_FOR_PICKUP also creates the delivery job.
    public boolean transition(int orderId, int restaurantId, String from,
                              String to, String customerMessage) {

        return DaoUtil.tx(c -> {

            if (DaoUtil.update(c, "UPDATE orders SET order_status = ? "
                    + "WHERE order_id = ? AND restaurant_id = ? AND order_status = ? "
                    + "AND EXISTS (SELECT 1 FROM payments p WHERE p.order_id = orders.order_id "
                    + "AND (p.payment_method = 'COD' OR p.payment_status = 'SUCCESS'))",
                    to, orderId, restaurantId, from) != 1) {
                return false;
            }

            if ("READY_FOR_PICKUP".equals(to)) {
                DaoUtil.insert(c, "INSERT INTO deliveries (order_id, delivery_status) "
                        + "VALUES (?, 'WAITING')", orderId);
            }

            java.util.List<Row> owner = DaoUtil.query(c,
                    "SELECT user_id FROM orders WHERE order_id = ?", orderId);

            NotificationDAO.push(c, owner.get(0).i("user_id"),
                    "Order #" + orderId + " update", customerMessage);
            return true;
        });
    }

    // Cancels an order if it is still in one of the allowed statuses.
    // userFilter / restaurantFilter: 0 = no extra check.
    // Paid online orders get a PENDING refund (processed by the admin).
    public boolean cancel(int orderId, int userFilter, int restaurantFilter,
                          int actorUserId, String reason, String[] allowedFrom) {

        return DaoUtil.tx(c -> {

            java.util.List<Object> params = new java.util.ArrayList<>();
            params.add(orderId);

            StringBuilder marks = new StringBuilder();
            for (int i = 0; i < allowedFrom.length; i++) {
                marks.append(i == 0 ? "?" : ",?");
                params.add(allowedFrom[i]);
            }

            String sql = "UPDATE orders SET order_status = 'CANCELLED' "
                    + "WHERE order_id = ? AND order_status IN (" + marks + ")";

            if (userFilter > 0) {
                sql += " AND user_id = ?";
                params.add(userFilter);
            }
            if (restaurantFilter > 0) {
                sql += " AND restaurant_id = ?";
                params.add(restaurantFilter);
            }

            if (DaoUtil.update(c, sql, params.toArray()) != 1) {
                return false;
            }

            DaoUtil.insert(c, "INSERT INTO cancellations (order_id, cancelled_by_user_id, "
                    + "cancellation_reason) VALUES (?, ?, ?)", orderId, actorUserId, reason);

            java.util.List<Row> pay = DaoUtil.query(c, "SELECT payment_id, payment_status, "
                    + "amount FROM payments WHERE order_id = ? "
                    + "ORDER BY payment_id DESC LIMIT 1", orderId);

            if (!pay.isEmpty()) {
                Row p = pay.get(0);
                if ("SUCCESS".equals(p.s("payment_status"))) {
                    DaoUtil.insert(c, "INSERT INTO refunds (payment_id, refund_amount, "
                            + "refund_reason, refund_status) VALUES (?, ?, ?, 'PENDING')",
                            p.i("payment_id"), p.d("amount"), reason);
                } else if ("PENDING".equals(p.s("payment_status"))) {
                    DaoUtil.update(c, "UPDATE payments SET payment_status = 'FAILED' "
                            + "WHERE payment_id = ?", p.i("payment_id"));
                }
            }

            DaoUtil.update(c, "UPDATE deliveries SET delivery_status = 'FAILED' "
                    + "WHERE order_id = ? AND delivery_status = 'WAITING'", orderId);

            java.util.List<Row> o = DaoUtil.query(c,
                    "SELECT user_id, restaurant_id FROM orders WHERE order_id = ?", orderId);

            if (o.get(0).i("user_id") == actorUserId) {
                NotificationDAO.pushToOwner(c, o.get(0).i("restaurant_id"),
                        "Order #" + orderId + " cancelled",
                        "The customer cancelled this order. Reason: " + reason);
            } else {
                NotificationDAO.push(c, o.get(0).i("user_id"),
                        "Order #" + orderId + " cancelled",
                        "Your order was cancelled. Reason: " + reason
                        + ". If you paid online, a refund will be processed.");
            }
            return true;
        });
    }
}
