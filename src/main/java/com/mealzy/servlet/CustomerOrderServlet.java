package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.dao.Row;
import com.mealzy.service.OrderService;
import com.mealzy.service.ReviewService;
import com.mealzy.util.Constants;
import com.mealzy.util.Result;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/customer/orders", "/customer/order",
        "/customer/order/cancel", "/customer/order/review", "/customer/pay"})
public class CustomerOrderServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private OrderService orderService = new OrderService();
    private ReviewService reviewService = new ReviewService();

    @Override
    protected int requiredRole() {
        return Constants.ROLE_CUSTOMER;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int userId = uid(request);
        String path = request.getServletPath();

        if ("/customer/orders".equals(path)) {
            request.setAttribute("orders", orderService.getUserOrders(userId));
            view(request, response, "customer/orders");
            return;
        }

        int orderId = num(request, "/customer/pay".equals(path) ? "orderId" : "id", 0);
        Row order = orderService.getUserOrder(orderId, userId);

        if (order == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found.");
            return;
        }

        request.setAttribute("order", order);

        if ("/customer/pay".equals(path)) {

            boolean payable = "ONLINE".equals(order.s("payment_method"))
                    && "PENDING".equals(order.s("order_status"))
                    && !"SUCCESS".equals(order.s("payment_status"));

            if (!payable) {
                go(request, response, "/customer/order?id=" + orderId);
                return;
            }

            view(request, response, "customer/pay");
            return;
        }

        view(request, response, "customer/order-detail");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int userId = uid(request);
        String path = request.getServletPath();

        if ("/customer/pay".equals(path)) {

            int orderId = num(request, "orderId", 0);
            boolean success = "success".equals(request.getParameter("result"));

            Result result = orderService.payOnline(userId, orderId, success);
            flash(request, result);

            if (success && result.success) {
                go(request, response, "/customer/order?id=" + orderId);
            } else {
                go(request, response, "/customer/pay?orderId=" + orderId);
            }
            return;
        }

        int orderId = num(request, "orderId", 0);

        if ("/customer/order/cancel".equals(path)) {
            flash(request, orderService.cancelByCustomer(userId, orderId,
                    str(request, "reason")));
        } else if ("/customer/order/review".equals(path)) {
            flash(request, reviewService.submitReview(userId, orderId,
                    num(request, "rating", 0), str(request, "comment")));
        }

        go(request, response, "/customer/order?id=" + orderId);
    }
}
