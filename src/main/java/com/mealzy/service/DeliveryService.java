package com.mealzy.service;

import com.mealzy.dao.DeliveryDAO;
import com.mealzy.model.Delivery;

public class DeliveryService {

    private DeliveryDAO deliveryDAO = new DeliveryDAO();

    public boolean createDelivery(Delivery delivery) {

        if (delivery == null) {
            return false;
        }

        if (delivery.getOrderId() <= 0) {
            return false;
        }

        return deliveryDAO.createDelivery(delivery);
    }

    public Delivery getDeliveryByOrderId(int orderId) {

        if (orderId <= 0) {
            return null;
        }

        return deliveryDAO.getDeliveryByOrderId(orderId);
    }

    // ===== Added for delivery partners =====

    private com.mealzy.dao.OrderDAO orderDAO = new com.mealzy.dao.OrderDAO();

    public java.util.List<com.mealzy.dao.Row> getWaiting(String city) {
        java.util.List<com.mealzy.dao.Row> list = orderDAO.findViews(
                "d.delivery_status = 'WAITING' AND LOWER(r.city) = LOWER(?)", city);
        orderDAO.attachItems(list);
        return list;
    }

    // The partner's current job (null if none)
    public com.mealzy.dao.Row getActive(int partnerId) {
        java.util.List<com.mealzy.dao.Row> list = orderDAO.findViews(
                "da.partner_id = ? AND da.assignment_status = 'ACCEPTED' "
                + "AND d.delivery_status IN ('ASSIGNED', 'PICKED_UP', 'OUT_FOR_DELIVERY')",
                partnerId);
        orderDAO.attachItems(list);
        return list.isEmpty() ? null : list.get(0);
    }

    public java.util.List<com.mealzy.dao.Row> getHistory(int partnerId) {
        return orderDAO.findViews("da.partner_id = ? AND d.delivery_status = 'DELIVERED'",
                partnerId);
    }

    public boolean claim(int deliveryId, int partnerId) {
        return deliveryId > 0 && deliveryDAO.claim(deliveryId, partnerId);
    }

    public boolean advance(int deliveryId, int partnerId) {
        return deliveryId > 0 && deliveryDAO.advance(deliveryId, partnerId);
    }
}
