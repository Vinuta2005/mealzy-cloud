package com.mealzy.service;

import java.util.List;

import com.mealzy.dao.OrderItemDAO;
import com.mealzy.model.OrderItem;

public class OrderItemService {

    private OrderItemDAO orderItemDAO = new OrderItemDAO();

    public boolean addOrderItem(OrderItem item) {

        if (item == null) {
            return false;
        }

        if (item.getOrderId() <= 0) {
            return false;
        }

        if (item.getFoodItemId() <= 0) {
            return false;
        }

        if (item.getQuantity() <= 0) {
            return false;
        }

        if (item.getPrice() == null || item.getSubtotal() == null) {
            return false;
        }

        return orderItemDAO.addOrderItem(item);
    }

    public List<OrderItem> getOrderItems(int orderId) {

        if (orderId <= 0) {
            return null;
        }

        return orderItemDAO.getOrderItems(orderId);
    }
}
