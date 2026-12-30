package com.mealzy.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import com.mealzy.dao.Row;
import com.mealzy.model.Cart;
import com.mealzy.service.AddressService;
import com.mealzy.service.CartService;
import com.mealzy.service.CheckoutService;
import com.mealzy.service.CouponService;
import com.mealzy.util.Constants;
import com.mealzy.util.Result;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/customer/checkout")
public class CheckoutServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private CartService cartService = new CartService();
    private AddressService addressService = new AddressService();
    private CouponService couponService = new CouponService();
    private CheckoutService checkoutService = new CheckoutService();

    @Override
    protected int requiredRole() {
        return Constants.ROLE_CUSTOMER;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int userId = uid(request);

        Cart cart = cartService.getActiveCart(userId);
        List<Row> lines = cart == null ? null : cartService.getLines(cart.getCartId());

        if (lines == null || lines.isEmpty()) {
            flash(request, false, "Your cart is empty.");
            go(request, response, "/customer/cart");
            return;
        }

        BigDecimal subtotal = CartService.subtotal(lines);

        String code = str(request, "couponCode");
        CouponService.Applied applied = couponService.evaluate(code, subtotal);

        BigDecimal discount = applied.error == null ? applied.discount : BigDecimal.ZERO;
        BigDecimal total = subtotal.subtract(discount).add(Constants.DELIVERY_FEE);

        request.setAttribute("lines", lines);
        request.setAttribute("addresses", addressService.getAddresses(userId));
        request.setAttribute("subtotal", subtotal);
        request.setAttribute("discount", discount);
        request.setAttribute("deliveryFee", Constants.DELIVERY_FEE);
        request.setAttribute("total", total);
        request.setAttribute("couponCode", code);
        request.setAttribute("couponError", applied.error);
        request.setAttribute("couponApplied", applied.coupon != null);
        request.setAttribute("selectedAddress", num(request, "addressId", 0));

        view(request, response, "customer/checkout");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String method = str(request, "paymentMethod");

        Result result = checkoutService.placeOrder(uid(request),
                num(request, "addressId", 0), method,
                str(request, "couponCode"), str(request, "instructions"));

        if (!result.success) {
            flash(request, result);
            go(request, response, "/customer/checkout");
            return;
        }

        if ("ONLINE".equals(method)) {
            go(request, response, "/customer/pay?orderId=" + result.id);
        } else {
            flash(request, true, "Order placed! Pay cash when it arrives.");
            go(request, response, "/customer/order?id=" + result.id);
        }
    }
}
