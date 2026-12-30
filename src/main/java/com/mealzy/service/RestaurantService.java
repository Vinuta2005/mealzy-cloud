package com.mealzy.service;

import java.util.List;

import com.mealzy.dao.RestaurantDAO;
import com.mealzy.model.Restaurant;
import com.mealzy.model.User;
import com.mealzy.util.PasswordUtil;

public class RestaurantService {

    private RestaurantDAO restaurantDAO = new RestaurantDAO();

    // Register restaurant owner and restaurant
    public boolean registerRestaurantOwner(
            User user, Restaurant restaurant) {

        if (user == null || restaurant == null) {
            return false;
        }

        if (user.getFullName() == null
                || user.getFullName().trim().isEmpty()) {
            return false;
        }

        if (user.getEmail() == null
                || user.getEmail().trim().isEmpty()) {
            return false;
        }

        if (user.getPhone() == null
                || user.getPhone().trim().isEmpty()) {
            return false;
        }

        if (user.getPassword() == null
                || user.getPassword().trim().isEmpty()) {
            return false;
        }

        if (restaurant.getRestaurantName() == null
                || restaurant.getRestaurantName().trim().isEmpty()) {
            return false;
        }

        if ( !com.mealzy.util.Valid.phone(restaurant.getPhone())) {
            return false;
        }

        if (restaurant.getAddress() == null
                || restaurant.getAddress().trim().isEmpty()) {
            return false;
        }

        if (restaurant.getCity() == null
                || restaurant.getCity().trim().isEmpty()) {
            return false;
        }

        if (restaurant.getState() == null
                || restaurant.getState().trim().isEmpty()) {
            return false;
        }

        if (restaurant.getPincode() == null
                || restaurant.getPincode().trim().isEmpty()) {
            return false;
        }

        if (!com.mealzy.util.Valid.email(user.getEmail().trim())
                || !com.mealzy.util.Valid.phone(user.getPhone())
                || !com.mealzy.util.Valid.password(user.getPassword())) {
            return false;
        }

        user.setEmail(user.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        user.setPhone(user.getPhone().trim());
        // Hash owner's password
        String hashedPassword =
                PasswordUtil.hashPassword(user.getPassword());

        if (hashedPassword == null) {
            return false;
        }

        user.setPassword(hashedPassword);

        return restaurantDAO.registerRestaurantOwner(
                user, restaurant);
    }

    // Get restaurant details using owner ID
    public Restaurant getRestaurantByOwnerId(int ownerUserId) {

        if (ownerUserId <= 0) {
            return null;
        }

        return restaurantDAO.getRestaurantByOwnerId(ownerUserId);
    }

    // Get all approved restaurants for customers
    public List<Restaurant> getApprovedRestaurants() {

        return restaurantDAO.getApprovedRestaurants();
    }

    // ===== Added for customers, owners and admin =====

    private com.mealzy.dao.RestaurantCategoryMappingDAO mappingDAO =
            new com.mealzy.dao.RestaurantCategoryMappingDAO();

    public List<com.mealzy.dao.Row> searchApproved(String q, int categoryId) {
        return restaurantDAO.searchApproved(q, categoryId);
    }

    public com.mealzy.dao.Row getApprovedRestaurantRow(int restaurantId) {
        return restaurantDAO.getApprovedRestaurantRow(restaurantId);
    }

    public java.util.List<Integer> getCategoryIds(int restaurantId) {
        return mappingDAO.getCategoryIds(restaurantId);
    }

    // Owner edits own restaurant details and cuisine categories
    public com.mealzy.util.Result updateRestaurant(Restaurant r, int ownerUserId,
                                                   int[] categoryIds) {

        if (!com.mealzy.util.Valid.text(r.getRestaurantName(), 2, 150)) {
            return com.mealzy.util.Result.fail("Please enter the restaurant name.");
        }
        if (!com.mealzy.util.Valid.phone(r.getPhone())) {
            return com.mealzy.util.Result.fail("Please enter a valid 10-digit Indian restaurant phone number.");
        }
        if (r.getEmail() != null && !r.getEmail().isEmpty()
                && !com.mealzy.util.Valid.email(r.getEmail())) {
            return com.mealzy.util.Result.fail("Please enter a valid restaurant email.");
        }
        if (!com.mealzy.util.Valid.text(r.getAddress(), 3, 255)
                || !com.mealzy.util.Valid.text(r.getCity(), 2, 100)
                || !com.mealzy.util.Valid.text(r.getState(), 2, 100)
                || !com.mealzy.util.Valid.pincode(r.getPincode())) {
            return com.mealzy.util.Result.fail("Please enter a complete address, city, state and pincode.");
        }

        if (!restaurantDAO.updateDetails(r, ownerUserId)) {
            return com.mealzy.util.Result.fail("Could not save your restaurant details.");
        }

        mappingDAO.replaceMappings(r.getRestaurantId(), categoryIds);
        return com.mealzy.util.Result.ok("Restaurant details saved.");
    }

    public boolean setOpen(int restaurantId, int ownerUserId, boolean open) {
        return restaurantDAO.setOpen(restaurantId, ownerUserId, open);
    }
}
