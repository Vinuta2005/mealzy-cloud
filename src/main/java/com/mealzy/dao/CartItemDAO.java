package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.DBConnection;
import com.mealzy.model.CartItem;

public class CartItemDAO {

    // Add a food item to the cart
    public boolean addCartItem(CartItem item) {

        String sql = "INSERT INTO cart_items "
                + "(cart_id, food_item_id, quantity) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, item.getCartId());
            statement.setInt(2, item.getFoodItemId());
            statement.setInt(3, item.getQuantity());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all items in a cart
    public List<CartItem> getCartItems(int cartId) {

        List<CartItem> items = new ArrayList<>();

        String sql = "SELECT * FROM cart_items WHERE cart_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, cartId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    CartItem item = new CartItem();

                    item.setCartItemId(result.getInt("cart_item_id"));
                    item.setCartId(result.getInt("cart_id"));
                    item.setFoodItemId(result.getInt("food_item_id"));
                    item.setQuantity(result.getInt("quantity"));
                    item.setAddedAt(result.getTimestamp("added_at"));

                    items.add(item);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    // Update the quantity of a cart item
    public boolean updateQuantity(int cartItemId, int quantity) {

        String sql = "UPDATE cart_items SET quantity = ? "
                + "WHERE cart_item_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, quantity);
            statement.setInt(2, cartItemId);

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Remove an item from the cart
    public boolean removeCartItem(int cartItemId) {

        String sql = "DELETE FROM cart_items WHERE cart_item_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, cartItemId);

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
