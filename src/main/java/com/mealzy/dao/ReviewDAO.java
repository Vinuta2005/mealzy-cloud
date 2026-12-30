package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.DBConnection;
import com.mealzy.model.Review;

public class ReviewDAO {

    public boolean addReview(Review review) {

        String sql = "INSERT INTO reviews "
                + "(order_id, user_id, restaurant_id, rating, review_comment) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, review.getOrderId());
            statement.setInt(2, review.getUserId());
            statement.setInt(3, review.getRestaurantId());
            statement.setInt(4, review.getRating());
            statement.setString(5, review.getReviewComment());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Review> getReviewsByRestaurant(int restaurantId) {

        List<Review> reviews = new ArrayList<>();

        String sql = "SELECT * FROM reviews WHERE restaurant_id = ? "
                + "ORDER BY created_at DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, restaurantId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Review review = new Review();

                    review.setReviewId(result.getInt("review_id"));
                    review.setOrderId(result.getInt("order_id"));
                    review.setUserId(result.getInt("user_id"));
                    review.setRestaurantId(result.getInt("restaurant_id"));
                    review.setRating(result.getInt("rating"));
                    review.setReviewComment(
                            result.getString("review_comment"));
                    review.setCreatedAt(
                            result.getTimestamp("created_at"));

                    reviews.add(review);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reviews;
    }

    // Reviews with the customer's name, newest first
    public java.util.List<Row> getReviewViews(int restaurantId) {
        return DaoUtil.query("SELECT rv.rating, rv.review_comment, rv.created_at, "
                + "u.full_name FROM reviews rv JOIN users u ON u.user_id = rv.user_id "
                + "WHERE rv.restaurant_id = ? ORDER BY rv.review_id DESC LIMIT 50",
                restaurantId);
    }
}
