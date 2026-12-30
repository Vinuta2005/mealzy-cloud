package com.mealzy.service;

import java.util.List;

import com.mealzy.dao.ReviewDAO;
import com.mealzy.model.Review;

public class ReviewService {

    private ReviewDAO reviewDAO = new ReviewDAO();

    public boolean addReview(Review review) {

        if (review == null) {
            return false;
        }

        if (review.getOrderId() <= 0) {
            return false;
        }

        if (review.getUserId() <= 0) {
            return false;
        }

        if (review.getRestaurantId() <= 0) {
            return false;
        }

        if (review.getRating() < 1 || review.getRating() > 5) {
            return false;
        }

        return reviewDAO.addReview(review);
    }

    public List<Review> getReviewsByRestaurantId(int restaurantId) {

        if (restaurantId <= 0) {
            return null;
        }

        return reviewDAO.getReviewsByRestaurant(restaurantId);
    }

    public java.util.List<com.mealzy.dao.Row> getReviewViews(int restaurantId) {
        return reviewDAO.getReviewViews(restaurantId);
    }

    // Only the customer of a DELIVERED order can review it, once
    public com.mealzy.util.Result submitReview(int userId, int orderId,
                                               int rating, String comment) {

        if (rating < 1 || rating > 5) {
            return com.mealzy.util.Result.fail("Please choose a rating from 1 to 5.");
        }

        com.mealzy.model.Order order = new com.mealzy.dao.OrderDAO().getOrderById(orderId);

        if (order == null || order.getUserId() != userId
                || !"DELIVERED".equals(order.getOrderStatus())) {
            return com.mealzy.util.Result.fail("You can only review your delivered orders.");
        }

        String text = comment == null ? "" : comment.trim();

        if (text.length() > 500) {
            text = text.substring(0, 500);
        }

        Review review = new Review();
        review.setOrderId(orderId);
        review.setUserId(userId);
        review.setRestaurantId(order.getRestaurantId());
        review.setRating(rating);
        review.setReviewComment(text.isEmpty() ? null : text);

        return reviewDAO.addReview(review)
                ? com.mealzy.util.Result.ok("Thank you for your review!")
                : com.mealzy.util.Result.fail("You have already reviewed this order.");
    }
}
