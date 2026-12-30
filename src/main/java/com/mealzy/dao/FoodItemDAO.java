package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.DBConnection;
import com.mealzy.model.FoodItem;

public class FoodItemDAO {

    // Add a new food item
    public boolean addFoodItem(FoodItem item) {

        String sql = "INSERT INTO food_items "
                + "(restaurant_id, food_category_id, item_name, "
                + "description, price, image_url) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, item.getRestaurantId());
            statement.setInt(2, item.getFoodCategoryId());
            statement.setString(3, item.getItemName());
            statement.setString(4, item.getDescription());
            statement.setBigDecimal(5, item.getPrice());
            statement.setString(6, item.getImageUrl());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all food items belonging to a restaurant
    public List<FoodItem> getFoodItemsByRestaurant(int restaurantId) {

        List<FoodItem> foodItems = new ArrayList<>();

        String sql = "SELECT * FROM food_items WHERE restaurant_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, restaurantId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    FoodItem item = new FoodItem();

                    item.setFoodItemId(result.getInt("food_item_id"));
                    item.setRestaurantId(result.getInt("restaurant_id"));
                    item.setFoodCategoryId(result.getInt("food_category_id"));
                    item.setItemName(result.getString("item_name"));
                    item.setDescription(result.getString("description"));
                    item.setPrice(result.getBigDecimal("price"));
                    item.setImageUrl(result.getString("image_url"));
                    item.setAvailable(result.getBoolean("is_available"));
                    item.setCreatedAt(result.getTimestamp("created_at"));

                    foodItems.add(item);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return foodItems;
    }

    // Update an existing food item
    public boolean updateFoodItem(FoodItem item) {

        String sql = "UPDATE food_items SET "
                + "food_category_id = ?, "
                + "item_name = ?, "
                + "description = ?, "
                + "price = ?, "
                + "image_url = ? "
                + "WHERE food_item_id = ? AND restaurant_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, item.getFoodCategoryId());
            statement.setString(2, item.getItemName());
            statement.setString(3, item.getDescription());
            statement.setBigDecimal(4, item.getPrice());
            statement.setString(5, item.getImageUrl());
            statement.setInt(6, item.getFoodItemId());
            statement.setInt(7, item.getRestaurantId());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a food item.
    // Cart rows that point to it are removed first. An item that was already
    // ordered cannot be deleted (order history needs it) - use "Unavailable".
    public boolean deleteFoodItem(int foodItemId, int restaurantId) {

        return DaoUtil.tx(c -> {

            DaoUtil.update(c, "DELETE ci FROM cart_items ci "
                    + "JOIN food_items f ON f.food_item_id = ci.food_item_id "
                    + "WHERE ci.food_item_id = ? AND f.restaurant_id = ?",
                    foodItemId, restaurantId);

            return DaoUtil.update(c, "DELETE FROM food_items "
                    + "WHERE food_item_id = ? AND restaurant_id = ?",
                    foodItemId, restaurantId) > 0;
        });
    }

    // Change food item availability
    public boolean updateFoodItemAvailability(
            int foodItemId, int restaurantId, boolean available) {

        String sql = "UPDATE food_items SET is_available = ? "
                + "WHERE food_item_id = ? AND restaurant_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setBoolean(1, available);
            statement.setInt(2, foodItemId);
            statement.setInt(3, restaurantId);

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== Added for customers =====

    // Available items of a restaurant, with category name
    public java.util.List<Row> getAvailableItems(int restaurantId) {
        return DaoUtil.query("SELECT f.*, c.category_name FROM food_items f "
                + "JOIN food_categories c ON c.food_category_id = f.food_category_id "
                + "WHERE f.restaurant_id = ? AND f.is_available = 1 "
                + "ORDER BY c.category_name, f.item_name", restaurantId);
    }

    // One item of an approved restaurant (null if not found)
    public Row getItemView(int foodItemId) {
        return DaoUtil.one("SELECT f.*, c.category_name, r.restaurant_name, r.is_open "
                + "FROM food_items f "
                + "JOIN food_categories c ON c.food_category_id = f.food_category_id "
                + "JOIN restaurants r ON r.restaurant_id = f.restaurant_id "
                + "WHERE f.food_item_id = ? AND r.approval_status = 'APPROVED'",
                foodItemId);
    }
}
