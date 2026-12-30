package com.mealzy.service;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

import com.mealzy.dao.CouponDAO;
import com.mealzy.dao.FoodCategoryDAO;
import com.mealzy.dao.RefundDAO;
import com.mealzy.dao.RestaurantCategoryDAO;
import com.mealzy.dao.RestaurantDAO;
import com.mealzy.dao.Row;
import com.mealzy.dao.StatsDAO;
import com.mealzy.dao.UserDAO;
import com.mealzy.model.Coupon;
import com.mealzy.util.Result;
import com.mealzy.util.Valid;

// Everything the admin screens need
public class AdminService {

    private StatsDAO statsDAO = new StatsDAO();
    private RestaurantDAO restaurantDAO = new RestaurantDAO();
    private UserDAO userDAO = new UserDAO();
    private FoodCategoryDAO foodCategoryDAO = new FoodCategoryDAO();
    private RestaurantCategoryDAO restaurantCategoryDAO = new RestaurantCategoryDAO();
    private CouponDAO couponDAO = new CouponDAO();
    private RefundDAO refundDAO = new RefundDAO();

    public Row stats() {
        return statsDAO.adminStats();
    }

    // ----- restaurants -----

    public List<Row> getRestaurants(String status) {
        return restaurantDAO.getAllForAdmin(status);
    }

    public Result setRestaurantStatus(int restaurantId, String status) {

        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)
                && !"SUSPENDED".equals(status) && !"PENDING".equals(status)) {
            return Result.fail("Invalid status.");
        }

        return restaurantDAO.updateApprovalStatus(restaurantId, status)
                ? Result.ok("Restaurant status changed to " + status + ".")
                : Result.fail("Could not change the restaurant status.");
    }

    // ----- users -----

    public List<Row> getUsers() {
        return userDAO.getAllUsersWithRoles();
    }

    public Result setUserStatus(int adminId, int userId, String status) {

        if (!"ACTIVE".equals(status) && !"BLOCKED".equals(status)) {
            return Result.fail("Invalid status.");
        }

        return userDAO.updateAccountStatus(userId, adminId, status)
                ? Result.ok("User account is now " + status + ".")
                : Result.fail("This account cannot be changed (admins and your own account are protected).");
    }

    // ----- food categories -----

    public Result addFoodCategory(String name, String description) {

        if (!Valid.text(name, 2, 100)) {
            return Result.fail("Please enter a category name (2 to 100 characters).");
        }

        return foodCategoryDAO.addCategory(name.trim(), description == null ? "" : description.trim())
                ? Result.ok("Food category added.")
                : Result.fail("Could not add the category.");
    }

    public Result updateFoodCategory(int id, String name, String description) {

        if (!Valid.text(name, 2, 100)) {
            return Result.fail("Please enter a category name (2 to 100 characters).");
        }

        return foodCategoryDAO.updateCategory(id, name.trim(), description == null ? "" : description.trim())
                ? Result.ok("Food category updated.")
                : Result.fail("Could not update the category.");
    }

    public Result deleteFoodCategory(int id) {
        return foodCategoryDAO.deleteCategory(id)
                ? Result.ok("Food category deleted.")
                : Result.fail("This category is used by food items and cannot be deleted.");
    }

    // ----- restaurant (cuisine) categories -----

    public Result addRestaurantCategory(String name) {

        if (!Valid.text(name, 2, 100)) {
            return Result.fail("Please enter a cuisine name (2 to 100 characters).");
        }

        return restaurantCategoryDAO.addCategory(name.trim())
                ? Result.ok("Cuisine added.")
                : Result.fail("Could not add the cuisine. It may already exist.");
    }

    public Result deleteRestaurantCategory(int id) {
        return restaurantCategoryDAO.deleteCategory(id)
                ? Result.ok("Cuisine deleted.")
                : Result.fail("Could not delete the cuisine.");
    }

    // ----- coupons -----

    public List<Row> getCoupons() {
        return couponDAO.getAllCoupons();
    }

    public Result createCoupon(String code, String type, String value, String minOrder,
                               String maxDiscount, String start, String expiry) {

        try {
            if (code == null || !code.trim().matches("^[A-Za-z0-9]{3,30}$")) {
                return Result.fail("Coupon code must be 3 to 30 letters or digits.");
            }
            if (!"PERCENTAGE".equals(type) && !"FIXED".equals(type)) {
                return Result.fail("Please choose a discount type.");
            }

            BigDecimal discountValue = new BigDecimal(value.trim());

            if (discountValue.signum() <= 0
                    || ("PERCENTAGE".equals(type)
                        && discountValue.compareTo(BigDecimal.valueOf(100)) > 0)) {
                return Result.fail("Discount value is not valid.");
            }

            Coupon c = new Coupon();
            c.setCouponCode(code.trim().toUpperCase());
            c.setDiscountType(type);
            c.setDiscountValue(discountValue);
            c.setMinimumOrderAmount(minOrder == null || minOrder.trim().isEmpty()
                    ? BigDecimal.ZERO : new BigDecimal(minOrder.trim()));
            c.setMaximumDiscount(maxDiscount == null || maxDiscount.trim().isEmpty()
                    ? null : new BigDecimal(maxDiscount.trim()));
            c.setStartDate(Date.valueOf(start));
            c.setExpiryDate(Date.valueOf(expiry));
            c.setActive(true);

            if (c.getExpiryDate().before(c.getStartDate())) {
                return Result.fail("Expiry date must be after the start date.");
            }

            return couponDAO.addCoupon(c)
                    ? Result.ok("Coupon created.")
                    : Result.fail("Could not create the coupon. The code may already exist.");

        } catch (IllegalArgumentException | NullPointerException e) {
            return Result.fail("Please check the numbers and dates you entered.");
        }
    }

    public Result setCouponActive(int couponId, boolean active) {
        return couponDAO.setActive(couponId, active)
                ? Result.ok(active ? "Coupon activated." : "Coupon deactivated.")
                : Result.fail("Could not update the coupon.");
    }

    // ----- refunds (simulated) -----

    public List<Row> getRefunds() {
        return refundDAO.getRefundViews();
    }

    public Result processRefund(int refundId) {
        return refundDAO.processRefund(refundId)
                ? Result.ok("Refund processed (simulated).")
                : Result.fail("This refund could not be processed.");
    }
}
