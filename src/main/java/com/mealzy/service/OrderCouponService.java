package com.mealzy.service;

import com.mealzy.dao.OrderCouponDAO;
import com.mealzy.model.OrderCoupon;

public class OrderCouponService {

    private OrderCouponDAO orderCouponDAO = new OrderCouponDAO();

    public boolean applyCoupon(OrderCoupon orderCoupon) {

        if (orderCoupon == null) {
            return false;
        }

        if (orderCoupon.getOrderId() <= 0) {
            return false;
        }

        if (orderCoupon.getCouponId() <= 0) {
            return false;
        }

        if (orderCoupon.getDiscountAmount() == null ||
                orderCoupon.getDiscountAmount().doubleValue() <= 0) {
            return false;
        }

        return orderCouponDAO.addOrderCoupon(orderCoupon);
    }
}
