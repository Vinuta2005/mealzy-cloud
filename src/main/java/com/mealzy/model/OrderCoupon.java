package com.mealzy.model;

import java.math.BigDecimal;

public class OrderCoupon {

    private int orderCouponId;
    private int orderId;
    private int couponId;
    private BigDecimal discountAmount;

    public OrderCoupon() {

    }

    public int getOrderCouponId() {
        return orderCouponId;
    }

    public void setOrderCouponId(int orderCouponId) {
        this.orderCouponId = orderCouponId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getCouponId() {
        return couponId;
    }

    public void setCouponId(int couponId) {
        this.couponId = couponId;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }
}
