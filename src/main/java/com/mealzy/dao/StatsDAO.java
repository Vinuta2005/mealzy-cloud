package com.mealzy.dao;

import java.util.List;

// Numbers for the owner and admin dashboards
public class StatsDAO {

    // Orders the restaurant can see: cash orders, or online orders that are paid
    private static final String VISIBLE =
            "(p.payment_method = 'COD' OR p.payment_status IN ('SUCCESS', 'REFUNDED'))";

    public Row ownerStats(int restaurantId) {

        Row stats = DaoUtil.one(
                "SELECT COUNT(*) AS total_orders, "
                + "COALESCE(SUM(o.order_status = 'DELIVERED'), 0) AS delivered, "
                + "COALESCE(SUM(o.order_status = 'CANCELLED'), 0) AS cancelled, "
                + "COALESCE(SUM(o.order_status = 'PENDING'), 0) AS pending, "
                + "COALESCE(SUM(DATE(o.placed_at) = CURDATE()), 0) AS today, "
                + "COALESCE(SUM(CASE WHEN o.order_status = 'DELIVERED' "
                + "THEN o.total_amount END), 0) AS revenue "
                + "FROM orders o LEFT JOIN payments p ON p.order_id = o.order_id "
                + "WHERE o.restaurant_id = ? AND " + VISIBLE, restaurantId);

        if (stats == null) {
            stats = new Row();
        }

        Row rating = DaoUtil.one("SELECT COALESCE(AVG(rating), 0) AS avg_rating, "
                + "COUNT(*) AS review_count FROM reviews WHERE restaurant_id = ?",
                restaurantId);

        if (rating != null) {
            stats.put("avg_rating", rating.get("avg_rating"));
            stats.put("review_count", rating.get("review_count"));
        }

        return stats;
    }

    public List<Row> topItems(int restaurantId) {
        return DaoUtil.query("SELECT oi.item_name, SUM(oi.quantity) AS qty "
                + "FROM order_items oi JOIN orders o ON o.order_id = oi.order_id "
                + "WHERE o.restaurant_id = ? AND o.order_status = 'DELIVERED' "
                + "GROUP BY oi.item_name ORDER BY qty DESC LIMIT 5", restaurantId);
    }

    public Row adminStats() {

        Row stats = new Row();

        stats.put("customers", 0);
        stats.put("owners", 0);
        stats.put("partners", 0);
        stats.put("admins", 0);

        for (Row r : DaoUtil.query("SELECT role_id, COUNT(*) AS c FROM user_roles "
                + "GROUP BY role_id")) {
            String key = r.i("role_id") == 1 ? "customers"
                    : r.i("role_id") == 2 ? "owners"
                    : r.i("role_id") == 3 ? "partners" : "admins";
            stats.put(key, r.i("c"));
        }

        stats.put("restPending", 0);
        stats.put("restApproved", 0);

        for (Row r : DaoUtil.query("SELECT approval_status AS s, COUNT(*) AS c "
                + "FROM restaurants GROUP BY approval_status")) {
            if ("PENDING".equals(r.s("s"))) {
                stats.put("restPending", r.i("c"));
            } else if ("APPROVED".equals(r.s("s"))) {
                stats.put("restApproved", r.i("c"));
            }
        }

        Row orders = DaoUtil.one("SELECT COUNT(*) AS total_orders, "
                + "COALESCE(SUM(order_status = 'DELIVERED'), 0) AS delivered, "
                + "COALESCE(SUM(order_status = 'CANCELLED'), 0) AS cancelled, "
                + "COALESCE(SUM(CASE WHEN order_status = 'DELIVERED' "
                + "THEN total_amount END), 0) AS revenue FROM orders");

        if (orders != null) {
            stats.putAll(orders);
        }

        Row refunds = DaoUtil.one("SELECT COUNT(*) AS c FROM refunds "
                + "WHERE refund_status = 'PENDING'");

        stats.put("pendingRefunds", refunds == null ? 0 : refunds.i("c"));

        return stats;
    }
}
