package com.mealzy.service;

import java.math.BigDecimal;
import java.util.List;

import com.mealzy.dao.AddressDAO;
import com.mealzy.dao.CartDAO;
import com.mealzy.dao.DaoUtil;
import com.mealzy.dao.OrderDAO;
import com.mealzy.dao.Row;
import com.mealzy.model.Cart;
import com.mealzy.util.Constants;
import com.mealzy.util.Result;

// Turns the customer's cart into an order. All prices are read from the
// database again here, so nothing sent by the browser can change the price.
public class CheckoutService {

    private CartDAO cartDAO = new CartDAO();
    private AddressDAO addressDAO = new AddressDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private CouponService couponService = new CouponService();

    public Result placeOrder(int userId, int addressId, String method,
                             String couponCode, String instructions) {

        if (!"COD".equals(method) && !"ONLINE".equals(method)) {
            return Result.fail("Please choose a payment method.");
        }

        Cart cart = cartDAO.getActiveCart(userId);

        if (cart == null) {
            return Result.fail("Your cart is empty.");
        }

        List<Row> lines = cartDAO.getCartLines(cart.getCartId());

        if (lines.isEmpty()) {
            return Result.fail("Your cart is empty.");
        }

        for (Row line : lines) {
            if (!line.b("is_available")) {
                return Result.fail("\"" + line.s("item_name")
                        + "\" is no longer available. Please remove it from your cart.");
            }
        }

        Row restaurant = DaoUtil.one("SELECT is_open, approval_status FROM restaurants "
                + "WHERE restaurant_id = ?", cart.getRestaurantId());

        if (restaurant == null || !"APPROVED".equals(restaurant.s("approval_status"))
                || !restaurant.b("is_open")) {
            return Result.fail("This restaurant is closed right now.");
        }

        if (addressDAO.getAddress(addressId, userId) == null) {
            return Result.fail("Please select a delivery address.");
        }

        BigDecimal subtotal = CartService.subtotal(lines);

        CouponService.Applied applied = couponService.evaluate(couponCode, subtotal);

        if (applied.error != null) {
            return Result.fail(applied.error);
        }

        BigDecimal total = subtotal.subtract(applied.discount).add(Constants.DELIVERY_FEE);

        String note = instructions == null ? "" : instructions.trim();

        if (note.length() > 500) {
            note = note.substring(0, 500);
        }

        int orderId = orderDAO.placeOrder(userId, cart.getRestaurantId(), addressId,
                cart.getCartId(), lines, total, note.isEmpty() ? null : note,
                applied.coupon == null ? null : applied.coupon.getCouponId(),
                applied.discount, method);

        if (orderId <= 0) {
            return Result.fail("We could not place your order. Please try again.");
        }

        return Result.ok("Order placed successfully!", orderId);
    }
}
