package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.mealzy.DBConnection;
import com.mealzy.model.RestaurantCategoryMapping;

public class RestaurantCategoryMappingDAO {

    // Assign a category to a restaurant
    public boolean addCategoryMapping(
            RestaurantCategoryMapping mapping) {

        String sql = "INSERT INTO restaurant_category_mapping "
                + "(restaurant_id, category_id) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, mapping.getRestaurantId());
            statement.setInt(2, mapping.getCategoryId());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public java.util.List<Integer> getCategoryIds(int restaurantId) {
        java.util.List<Integer> ids = new java.util.ArrayList<>();
        for (Row row : DaoUtil.query("SELECT category_id FROM "
                + "restaurant_category_mapping WHERE restaurant_id = ?", restaurantId)) {
            ids.add(row.i("category_id"));
        }
        return ids;
    }

    // Replace all categories of a restaurant with the given list
    public boolean replaceMappings(int restaurantId, int[] categoryIds) {
        return DaoUtil.tx(c -> {
            DaoUtil.update(c, "DELETE FROM restaurant_category_mapping "
                    + "WHERE restaurant_id = ?", restaurantId);
            for (int id : categoryIds) {
                DaoUtil.update(c, "INSERT IGNORE INTO restaurant_category_mapping "
                        + "(restaurant_id, category_id) VALUES (?, ?)", restaurantId, id);
            }
            return true;
        });
    }
}
