package com.mealzy.service;

import com.mealzy.dao.CouponDAO;
import com.mealzy.model.Coupon;

public class CouponService {

    private CouponDAO couponDAO = new CouponDAO();

    public boolean addCoupon(Coupon coupon) {

        if (coupon == null) {
            return false;
        }

        if (coupon.getCouponCode() == null ||
                coupon.getCouponCode().trim().isEmpty()) {
            return false;
        }

        if (coupon.getDiscountType() == null ||
                coupon.getDiscountType().trim().isEmpty()) {
            return false;
        }

        if (coupon.getDiscountValue() == null ||
                coupon.getDiscountValue().doubleValue() <= 0) {
            return false;
        }

        return couponDAO.addCoupon(coupon);
    }

    public Coupon getCouponByCode(String couponCode) {

        if (couponCode == null || couponCode.trim().isEmpty()) {
            return null;
        }

        return couponDAO.getCouponByCode(couponCode);
    }

    // Result of checking a coupon code against a cart subtotal
    public static class Applied {
        public Coupon coupon;
        public java.math.BigDecimal discount = java.math.BigDecimal.ZERO;
        public String error;
    }

    // Empty code = no coupon (no error)
    public Applied evaluate(String code, java.math.BigDecimal subtotal) {

        Applied applied = new Applied();

        if (code == null || code.trim().isEmpty()) {
            return applied;
        }

        Coupon c = couponDAO.getCouponByCode(code.trim());

        if (c == null || !c.isActive()) {
            applied.error = "This coupon code is not valid.";
            return applied;
        }

        java.time.LocalDate today = java.time.LocalDate.now();

        if (c.getStartDate().toLocalDate().isAfter(today)
                || c.getExpiryDate().toLocalDate().isBefore(today)) {
            applied.error = "This coupon is not valid today.";
            return applied;
        }

        if (c.getMinimumOrderAmount() != null
                && subtotal.compareTo(c.getMinimumOrderAmount()) < 0) {
            applied.error = "Minimum order for this coupon is "
                    + com.mealzy.util.HtmlUtil.money(c.getMinimumOrderAmount()) + ".";
            return applied;
        }

        java.math.BigDecimal discount;

        if ("PERCENTAGE".equals(c.getDiscountType())) {
            discount = subtotal.multiply(c.getDiscountValue())
                    .divide(java.math.BigDecimal.valueOf(100), 2,
                            java.math.RoundingMode.HALF_UP);
        } else {
            discount = c.getDiscountValue();
        }

        if (c.getMaximumDiscount() != null
                && discount.compareTo(c.getMaximumDiscount()) > 0) {
            discount = c.getMaximumDiscount();
        }

        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }

        applied.coupon = c;
        applied.discount = discount.setScale(2, java.math.RoundingMode.HALF_UP);
        return applied;
    }
}
