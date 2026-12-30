package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.DBConnection;
import com.mealzy.model.FoodCategory;

public class FoodCategoryDAO {

    // Get all food categories
    public List<FoodCategory> getAllFoodCategories() {

        List<FoodCategory> categories = new ArrayList<>();

        String sql = "SELECT * FROM food_categories";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                FoodCategory category = new FoodCategory();

                category.setFoodCategoryId(
                        result.getInt("food_category_id"));

                category.setCategoryName(
                        result.getString("category_name"));

                category.setDescription(
                        result.getString("description"));

                categories.add(category);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }

    // ===== Added for admin category management =====

    public boolean addCategory(String name, String description) {
        return DaoUtil.update("INSERT INTO food_categories (category_name, description) "
                + "VALUES (?, ?)", name, description) > 0;
    }

    public boolean updateCategory(int id, String name, String description) {
        return DaoUtil.update("UPDATE food_categories SET category_name = ?, "
                + "description = ? WHERE food_category_id = ?", name, description, id) > 0;
    }

    // Fails when food items still use the category (database rule)
    public boolean deleteCategory(int id) {
        return DaoUtil.update("DELETE FROM food_categories "
                + "WHERE food_category_id = ?", id) > 0;
    }
}
