package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.DBConnection;
import com.mealzy.model.RestaurantCategory;

public class RestaurantCategoryDAO {

    // Get all restaurant categories
    public List<RestaurantCategory> getAllCategories() {

        List<RestaurantCategory> categories = new ArrayList<>();

        String sql = "SELECT * FROM restaurant_categories";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                RestaurantCategory category =
                        new RestaurantCategory();

                category.setCategoryId(
                        result.getInt("category_id"));

                category.setCategoryName(
                        result.getString("category_name"));

                categories.add(category);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }

    public boolean addCategory(String name) {
        return DaoUtil.update("INSERT INTO restaurant_categories (category_name) "
                + "VALUES (?)", name) > 0;
    }

    public boolean deleteCategory(int categoryId) {
        return DaoUtil.tx(c -> {
            DaoUtil.update(c, "DELETE FROM restaurant_category_mapping "
                    + "WHERE category_id = ?", categoryId);
            return DaoUtil.update(c, "DELETE FROM restaurant_categories "
                    + "WHERE category_id = ?", categoryId) == 1;
        });
    }
}
