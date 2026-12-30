package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.DBConnection;
import com.mealzy.model.OrderItem;

public class OrderItemDAO {

    public boolean addOrderItem(OrderItem item) {

        String sql = "INSERT INTO order_items "
                + "(order_id, food_item_id, item_name, quantity, price, subtotal) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, item.getOrderId());
            statement.setInt(2, item.getFoodItemId());
            statement.setString(3, item.getItemName());
            statement.setInt(4, item.getQuantity());
            statement.setBigDecimal(5, item.getPrice());
            statement.setBigDecimal(6, item.getSubtotal());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<OrderItem> getOrderItems(int orderId) {

        List<OrderItem> items = new ArrayList<>();

        String sql = "SELECT * FROM order_items WHERE order_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    OrderItem item = new OrderItem();

                    item.setOrderItemId(result.getInt("order_item_id"));
                    item.setOrderId(result.getInt("order_id"));
                    item.setFoodItemId(result.getInt("food_item_id"));
                    item.setItemName(result.getString("item_name"));
                    item.setQuantity(result.getInt("quantity"));
                    item.setPrice(result.getBigDecimal("price"));
                    item.setSubtotal(result.getBigDecimal("subtotal"));

                    items.add(item);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }
}
