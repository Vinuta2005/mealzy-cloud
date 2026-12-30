package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.Cart;

public class CartDAO {

    // Create a new cart
    public boolean createCart(Cart cart) {

        String sql = "INSERT INTO carts (user_id, restaurant_id) "
                + "VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, cart.getUserId());
            statement.setInt(2, cart.getRestaurantId());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get the active cart of a customer
    public Cart getActiveCart(int userId) {

        String sql = "SELECT * FROM carts "
                + "WHERE user_id = ? AND cart_status = 'ACTIVE' "
                + "ORDER BY cart_id DESC LIMIT 1";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Cart cart = new Cart();

                    cart.setCartId(result.getInt("cart_id"));
                    cart.setUserId(result.getInt("user_id"));
                    cart.setRestaurantId(result.getInt("restaurant_id"));
                    cart.setCartStatus(result.getString("cart_status"));
                    cart.setCreatedAt(result.getTimestamp("created_at"));

                    return cart;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ===== Added for the shopping cart =====

    // Adds a food item to the customer's active cart.
    // Returns: OK, UNAVAILABLE, OTHER_RESTAURANT or ERROR
    public String addToCart(int userId, int foodItemId, int qty, boolean replace) {

        final String[] result = {"ERROR"};
        final int max = com.mealzy.util.Constants.MAX_ITEM_QTY;

        DaoUtil.tx(c -> {

            java.util.List<Row> food = DaoUtil.query(c,
                    "SELECT f.restaurant_id FROM food_items f "
                    + "JOIN restaurants r ON r.restaurant_id = f.restaurant_id "
                    + "WHERE f.food_item_id = ? AND f.is_available = 1 "
                    + "AND r.approval_status = 'APPROVED' AND r.is_open = 1",
                    foodItemId);

            if (food.isEmpty()) {
                result[0] = "UNAVAILABLE";
                return false;
            }

            int restaurantId = food.get(0).i("restaurant_id");
            int cartId = 0;

            java.util.List<Row> carts = DaoUtil.query(c,
                    "SELECT cart_id, restaurant_id FROM carts "
                    + "WHERE user_id = ? AND cart_status = 'ACTIVE' "
                    + "ORDER BY cart_id DESC LIMIT 1 FOR UPDATE", userId);

            if (!carts.isEmpty()) {
                if (carts.get(0).i("restaurant_id") == restaurantId) {
                    cartId = carts.get(0).i("cart_id");
                } else if (replace) {
                    DaoUtil.update(c, "UPDATE carts SET cart_status = 'ABANDONED' "
                            + "WHERE user_id = ? AND cart_status = 'ACTIVE'", userId);
                } else {
                    result[0] = "OTHER_RESTAURANT";
                    return false;
                }
            }

            if (cartId == 0) {
                cartId = DaoUtil.insert(c, "INSERT INTO carts (user_id, restaurant_id) "
                        + "VALUES (?, ?)", userId, restaurantId);
            }

            java.util.List<Row> existing = DaoUtil.query(c,
                    "SELECT cart_item_id, quantity FROM cart_items "
                    + "WHERE cart_id = ? AND food_item_id = ?", cartId, foodItemId);

            if (existing.isEmpty()) {
                DaoUtil.insert(c, "INSERT INTO cart_items (cart_id, food_item_id, quantity) "
                        + "VALUES (?, ?, ?)", cartId, foodItemId, Math.min(qty, max));
            } else {
                DaoUtil.update(c, "UPDATE cart_items SET quantity = ? "
                        + "WHERE cart_item_id = ?",
                        Math.addExact(existing.get(0).i("quantity"), qty),
                        existing.get(0).i("cart_item_id"));
            }

            result[0] = "OK";
            return true;
        });

        return result[0];
    }

    // Cart lines with current food name, price and availability
    public java.util.List<Row> getCartLines(int cartId) {
        return DaoUtil.query("SELECT ci.cart_item_id, ci.food_item_id, ci.quantity, "
                + "f.item_name, f.price, f.image_url, f.is_available, f.restaurant_id, "
                + "(f.price * ci.quantity) AS line_total "
                + "FROM cart_items ci "
                + "JOIN food_items f ON f.food_item_id = ci.food_item_id "
                + "WHERE ci.cart_id = ? ORDER BY ci.cart_item_id", cartId);
    }

    public boolean updateQuantityForUser(int userId, int cartItemId, int quantity) {
        return DaoUtil.update("UPDATE cart_items ci JOIN carts c ON c.cart_id = ci.cart_id "
                + "JOIN food_items f ON f.food_item_id=ci.food_item_id JOIN restaurants r ON r.restaurant_id=f.restaurant_id "
                + "SET ci.quantity = ? WHERE ci.cart_item_id = ? AND c.user_id = ? "
                + "AND (? <= ci.quantity OR (f.is_available=1 AND r.is_open=1 AND r.approval_status='APPROVED')) "
                + "AND c.cart_status = 'ACTIVE'", quantity, cartItemId, userId, quantity) > 0;
    }

    public boolean removeItemForUser(int userId, int cartItemId) {
        return DaoUtil.update("DELETE ci FROM cart_items ci JOIN carts c "
                + "ON c.cart_id = ci.cart_id WHERE ci.cart_item_id = ? "
                + "AND c.user_id = ? AND c.cart_status = 'ACTIVE'",
                cartItemId, userId) > 0;
    }

    public boolean decrement(int userId,int foodId){
        return DaoUtil.tx(c -> {
            var rows=DaoUtil.query(c,"SELECT ci.cart_item_id,ci.quantity FROM carts c JOIN cart_items ci ON ci.cart_id=c.cart_id "
                 +"WHERE c.user_id=? AND c.cart_status='ACTIVE' AND ci.food_item_id=? FOR UPDATE",userId,foodId);
            if(rows.size()!=1)return false;
            Row row=rows.get(0);
            if(row.i("quantity")<=1)return true;
            String sql=
                    "UPDATE cart_items SET quantity=quantity-1 WHERE cart_item_id=?";
            return DaoUtil.update(c,sql,row.i("cart_item_id"))==1;
        });
    }

    public void clearCart(int userId) {
        DaoUtil.update("UPDATE carts SET cart_status = 'ABANDONED' "
                + "WHERE user_id = ? AND cart_status = 'ACTIVE'", userId);
    }

    // Total quantity in the active cart (for the menu bar badge)
    public int countItems(int userId) {
        Row row = DaoUtil.one("SELECT COALESCE(SUM(ci.quantity), 0) AS n "
                + "FROM cart_items ci JOIN carts c ON c.cart_id = ci.cart_id "
                + "WHERE c.user_id = ? AND c.cart_status = 'ACTIVE'", userId);
        return row == null ? 0 : row.i("n");
    }
}
