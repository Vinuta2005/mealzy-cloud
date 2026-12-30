package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.DBConnection;
import com.mealzy.model.Restaurant;
import com.mealzy.model.User;

public class RestaurantDAO {

    // Register owner and restaurant together
    public boolean registerRestaurantOwner(
            User user, Restaurant restaurant) {

        String userSql = "INSERT INTO users "
                + "(full_name, email, phone, password) "
                + "VALUES (?, ?, ?, ?)";

        String roleSql = "INSERT INTO user_roles "
                + "(user_id, role_id) VALUES (?, ?)";

        String restaurantSql = "INSERT INTO restaurants "
                + "(owner_user_id, restaurant_name, description, phone, "
                + "email, address, city, state, pincode) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return false;
        }

        try (Connection con = connection) {

            con.setAutoCommit(false);

            try {
                // Step 1: Save owner account
                int ownerUserId;

                try (PreparedStatement userStatement =
                        con.prepareStatement(
                                userSql,
                                java.sql.Statement.RETURN_GENERATED_KEYS)) {

                    userStatement.setString(1, user.getFullName());
                    userStatement.setString(2, user.getEmail());
                    userStatement.setString(3, user.getPhone());
                    userStatement.setString(4, user.getPassword());

                    userStatement.executeUpdate();

                    try (ResultSet keys =
                            userStatement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Owner ID was not generated.");
                        }

                        ownerUserId = keys.getInt(1);
                    }
                }

                // Step 2: Assign Restaurant Owner role
                try (PreparedStatement roleStatement =
                        con.prepareStatement(roleSql)) {

                    roleStatement.setInt(1, ownerUserId);
                    roleStatement.setInt(2, 2);

                    roleStatement.executeUpdate();
                }

                // Step 3: Save restaurant details
                try (PreparedStatement restaurantStatement =
                        con.prepareStatement(restaurantSql)) {

                    restaurantStatement.setInt(1, ownerUserId);
                    restaurantStatement.setString(
                            2, restaurant.getRestaurantName());
                    restaurantStatement.setString(
                            3, restaurant.getDescription());
                    restaurantStatement.setString(
                            4, restaurant.getPhone());
                    restaurantStatement.setString(
                            5, restaurant.getEmail());
                    restaurantStatement.setString(
                            6, restaurant.getAddress());
                    restaurantStatement.setString(
                            7, restaurant.getCity());
                    restaurantStatement.setString(
                            8, restaurant.getState());
                    restaurantStatement.setString(
                            9, restaurant.getPincode());

                    restaurantStatement.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {

                con.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }

    // Get restaurant details using owner user ID
    public Restaurant getRestaurantByOwnerId(int ownerUserId) {

        String sql = "SELECT * FROM restaurants WHERE owner_user_id = ?";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return null;
        }

        try (Connection con = connection;
             PreparedStatement statement = con.prepareStatement(sql)) {

            statement.setInt(1, ownerUserId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Restaurant restaurant = new Restaurant();

                    restaurant.setRestaurantId(
                            result.getInt("restaurant_id"));

                    restaurant.setOwnerUserId(
                            result.getInt("owner_user_id"));

                    restaurant.setRestaurantName(
                            result.getString("restaurant_name"));

                    restaurant.setDescription(
                            result.getString("description"));

                    restaurant.setPhone(
                            result.getString("phone"));

                    restaurant.setEmail(
                            result.getString("email"));

                    restaurant.setAddress(
                            result.getString("address"));

                    restaurant.setCity(
                            result.getString("city"));

                    restaurant.setState(
                            result.getString("state"));

                    restaurant.setPincode(
                            result.getString("pincode"));

                    restaurant.setApprovalStatus(
                            result.getString("approval_status"));

                    restaurant.setOpen(
                            result.getBoolean("is_open"));

                    restaurant.setCreatedAt(
                            result.getTimestamp("created_at"));

                    return restaurant;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get all admin-approved restaurants for customers
    public List<Restaurant> getApprovedRestaurants() {

        List<Restaurant> restaurants = new ArrayList<>();

        String sql = "SELECT * FROM restaurants "
                + "WHERE approval_status = 'APPROVED' "
                + "ORDER BY restaurant_id DESC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return restaurants;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Restaurant restaurant = new Restaurant();

                    restaurant.setRestaurantId(
                            result.getInt("restaurant_id"));

                    restaurant.setOwnerUserId(
                            result.getInt("owner_user_id"));

                    restaurant.setRestaurantName(
                            result.getString("restaurant_name"));

                    restaurant.setDescription(
                            result.getString("description"));

                    restaurant.setPhone(
                            result.getString("phone"));

                    restaurant.setEmail(
                            result.getString("email"));

                    restaurant.setAddress(
                            result.getString("address"));

                    restaurant.setCity(
                            result.getString("city"));

                    restaurant.setState(
                            result.getString("state"));

                    restaurant.setPincode(
                            result.getString("pincode"));

                    restaurant.setApprovalStatus(
                            result.getString("approval_status"));

                    restaurant.setOpen(
                            result.getBoolean("is_open"));

                    restaurant.setCreatedAt(
                            result.getTimestamp("created_at"));

                    restaurants.add(restaurant);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return restaurants;
    }

    // ===== Added for customer browsing, owner editing and admin =====

    // Approved restaurants with average rating and cuisine tags.
    // q = search text (may be empty), categoryId = food category (0 = all)
    public List<Row> searchApproved(String q, int categoryId) {

        StringBuilder sql = new StringBuilder(
                "SELECT r.*, COALESCE(AVG(rv.rating), 0) AS avg_rating, "
                + "COUNT(rv.review_id) AS review_count, "
                + "(SELECT GROUP_CONCAT(rc.category_name ORDER BY rc.category_name "
                + "SEPARATOR ' \u2022 ') FROM restaurant_category_mapping m "
                + "JOIN restaurant_categories rc ON rc.category_id = m.category_id "
                + "WHERE m.restaurant_id = r.restaurant_id) AS cuisines "
                + "FROM restaurants r "
                + "LEFT JOIN reviews rv ON rv.restaurant_id = r.restaurant_id "
                + "WHERE r.approval_status = 'APPROVED'");

        List<Object> params = new ArrayList<>();

        if (q != null && !q.trim().isEmpty()) {
            String like = "%" + q.trim() + "%";
            sql.append(" AND (r.restaurant_name LIKE ? OR r.city LIKE ? "
                    + "OR r.description LIKE ? OR EXISTS (SELECT 1 FROM food_items f2 "
                    + "WHERE f2.restaurant_id = r.restaurant_id AND f2.is_available = 1 "
                    + "AND f2.item_name LIKE ?))");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        if (categoryId == -1) {
            sql.append(" AND EXISTS (SELECT 1 FROM food_items i JOIN food_categories fc ON fc.food_category_id=i.food_category_id "
                + "WHERE i.restaurant_id=r.restaurant_id AND i.is_available=1 AND fc.category_name IN ('Indian','North Indian','South Indian','Biryani'))");
        } else if (categoryId > 0) {
            sql.append(" AND EXISTS (SELECT 1 FROM food_items f "
                    + "WHERE f.restaurant_id = r.restaurant_id AND f.is_available = 1 "
                    + "AND f.food_category_id = ?)");
            params.add(categoryId);
        }

        sql.append(" GROUP BY r.restaurant_id "
                + "ORDER BY r.is_open DESC, r.restaurant_id DESC");

        return DaoUtil.query(sql.toString(), params.toArray());
    }

    // One approved restaurant (null if missing or not approved)
    public Row getApprovedRestaurantRow(int restaurantId) {
        List<Row> rows = DaoUtil.query(
                "SELECT r.*, COALESCE(AVG(rv.rating), 0) AS avg_rating, "
                + "COUNT(rv.review_id) AS review_count, "
                + "(SELECT GROUP_CONCAT(rc.category_name ORDER BY rc.category_name "
                + "SEPARATOR ' \u2022 ') FROM restaurant_category_mapping m "
                + "JOIN restaurant_categories rc ON rc.category_id = m.category_id "
                + "WHERE m.restaurant_id = r.restaurant_id) AS cuisines "
                + "FROM restaurants r "
                + "LEFT JOIN reviews rv ON rv.restaurant_id = r.restaurant_id "
                + "WHERE r.restaurant_id = ? AND r.approval_status = 'APPROVED' "
                + "GROUP BY r.restaurant_id", restaurantId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public boolean updateDetails(Restaurant r, int ownerUserId) {
        return DaoUtil.update("UPDATE restaurants SET "
                + "latitude=IF(address=? AND city=? AND state=? AND pincode=?,latitude,NULL), "
                + "longitude=IF(address=? AND city=? AND state=? AND pincode=?,longitude,NULL), "
                + "restaurant_name = ?, "
                + "description = ?, phone = ?, email = ?, address = ?, city = ?, "
                + "state = ?, pincode = ? WHERE restaurant_id = ? AND owner_user_id = ?",
                r.getAddress(), r.getCity(), r.getState(), r.getPincode(),
                r.getAddress(), r.getCity(), r.getState(), r.getPincode(),
                r.getRestaurantName(), r.getDescription(), r.getPhone(),
                r.getEmail(), r.getAddress(), r.getCity(), r.getState(),
                r.getPincode(), r.getRestaurantId(), ownerUserId) > 0;
    }

    public boolean setOpen(int restaurantId, int ownerUserId, boolean open) {
        return DaoUtil.update("UPDATE restaurants SET is_open = ? "
                + "WHERE restaurant_id = ? AND owner_user_id = ?",
                open, restaurantId, ownerUserId) > 0;
    }

    // status = null or "" means all restaurants
    public List<Row> getAllForAdmin(String status) {
        String sql = "SELECT r.*, u.full_name AS owner_name, u.email AS owner_email "
                + "FROM restaurants r JOIN users u ON u.user_id = r.owner_user_id ";
        if (status != null && !status.isEmpty()) {
            return DaoUtil.query(sql + "WHERE r.approval_status = ? "
                    + "ORDER BY r.restaurant_id DESC", status);
        }
        return DaoUtil.query(sql + "ORDER BY r.restaurant_id DESC");
    }

    // Admin changes approval status and the owner gets a notification
    public boolean updateApprovalStatus(int restaurantId, String status) {

        return DaoUtil.tx(c -> {

            if (DaoUtil.update(c, "UPDATE restaurants SET approval_status = ? "
                    + "WHERE restaurant_id = ?", status, restaurantId) != 1) {
                return false;
            }

            NotificationDAO.pushToOwner(c, restaurantId,
                    "Restaurant status updated",
                    "Your restaurant status is now: " + status + ".");
            return true;
        });
    }
}
