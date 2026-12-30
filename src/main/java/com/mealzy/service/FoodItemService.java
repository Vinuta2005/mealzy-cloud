package com.mealzy.service;

import java.math.BigDecimal;
import java.util.List;

import com.mealzy.dao.FoodItemDAO;
import com.mealzy.model.FoodItem;

public class FoodItemService {

    private FoodItemDAO foodItemDAO = new FoodItemDAO();

    private static boolean validPhoto(String url) {
        return com.mealzy.util.Valid.optionalHttpUrl(url)
            || url.matches("(?:/[a-zA-Z0-9_-]+)?/menu-photos/[a-f0-9-]{36}\\.jpg")
            || url.matches("(?:/[a-zA-Z0-9_-]+)?/assets/(?:[a-zA-Z0-9_-]+/)*[a-zA-Z0-9_-]+\\.(?:jpg|jpeg|png|webp)");
    }

    // Add a new food item
    public boolean addFoodItem(FoodItem item) {

        if (item == null) {
            return false;
        }

        if (item.getRestaurantId() <= 0) {
            return false;
        }

        if (item.getFoodCategoryId() <= 0) {
            return false;
        }

        if (item.getItemName() == null
                || item.getItemName().trim().isEmpty()) {
            return false;
        }

        if (item.getPrice() == null
                || item.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        if (!validPhoto(item.getImageUrl())
                || item.getItemName().trim().length() > 150) {
            return false;
        }

        return foodItemDAO.addFoodItem(item);
    }

    // Get food items belonging to a restaurant
    public List<FoodItem> getFoodItemsByRestaurant(int restaurantId) {

        if (restaurantId <= 0) {
            return null;
        }

        return foodItemDAO.getFoodItemsByRestaurant(restaurantId);
    }

    // Update an existing food item
    public boolean updateFoodItem(FoodItem item) {

        if (item == null) {
            return false;
        }

        if (item.getFoodItemId() <= 0
                || item.getRestaurantId() <= 0
                || item.getFoodCategoryId() <= 0) {
            return false;
        }

        if (item.getItemName() == null
                || item.getItemName().trim().isEmpty()) {
            return false;
        }

        if (item.getPrice() == null
                || item.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        if (!validPhoto(item.getImageUrl())
                || item.getItemName().trim().length() > 150) {
            return false;
        }

        return foodItemDAO.updateFoodItem(item);
    }

    // Delete a food item
    public boolean deleteFoodItem(int foodItemId, int restaurantId) {

        if (foodItemId <= 0 || restaurantId <= 0) {
            return false;
        }

        return foodItemDAO.deleteFoodItem(foodItemId, restaurantId);
    }

    // Available items shown to customers
    public java.util.List<com.mealzy.dao.Row> getAvailableItems(int restaurantId) {
        return foodItemDAO.getAvailableItems(restaurantId);
    }

    public com.mealzy.dao.Row getItemView(int foodItemId) {
        return foodItemDAO.getItemView(foodItemId);
    }

    // Update food item availability
    public boolean updateFoodItemAvailability(
            int foodItemId, int restaurantId, boolean available) {

        if (foodItemId <= 0 || restaurantId <= 0) {
            return false;
        }

        return foodItemDAO.updateFoodItemAvailability(
                foodItemId, restaurantId, available);
    }
}
