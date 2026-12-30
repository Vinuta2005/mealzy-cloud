package com.mealzy.servlet;

import java.io.IOException;

import com.mealzy.service.AdminService;
import com.mealzy.service.FoodCategoryService;
import com.mealzy.service.OrderService;
import com.mealzy.service.RestaurantCategoryService;
import com.mealzy.util.Constants;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {
        "/admin/dashboard",
        "/admin/restaurants", "/admin/restaurant/status",
        "/admin/users", "/admin/user/status",
        "/admin/orders", "/admin/order/cancel",
        "/admin/categories", "/admin/category/add", "/admin/category/update",
        "/admin/category/delete", "/admin/cuisine/add", "/admin/cuisine/delete",
        "/admin/coupons", "/admin/coupon/add", "/admin/coupon/toggle",
        "/admin/refunds", "/admin/refund/process"})
public class AdminServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private AdminService adminService = new AdminService();
    private OrderService orderService = new OrderService();
    private FoodCategoryService foodCategoryService = new FoodCategoryService();
    private RestaurantCategoryService cuisineService = new RestaurantCategoryService();

    @Override
    protected int requiredRole() {
        return Constants.ROLE_ADMIN;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String filter = str(request, "status");
        request.setAttribute("filter", filter);

        switch (request.getServletPath()) {

            case "/admin/dashboard":
                request.setAttribute("stats", adminService.stats());
                view(request, response, "admin/dashboard");
                break;

            case "/admin/restaurants":
                request.setAttribute("restaurants", adminService.getRestaurants(filter));
                view(request, response, "admin/restaurants");
                break;

            case "/admin/users":
                request.setAttribute("users", adminService.getUsers());
                view(request, response, "admin/users");
                break;

            case "/admin/orders":
                request.setAttribute("orders", orderService.getAdminOrders(filter));
                view(request, response, "admin/orders");
                break;

            case "/admin/categories":
                request.setAttribute("foodCategories", foodCategoryService.getAllFoodCategories());
                request.setAttribute("cuisines", cuisineService.getAllCategories());
                view(request, response, "admin/categories");
                break;

            case "/admin/coupons":
                request.setAttribute("coupons", adminService.getCoupons());
                view(request, response, "admin/coupons");
                break;

            case "/admin/refunds":
                request.setAttribute("refunds", adminService.getRefunds());
                view(request, response, "admin/refunds");
                break;

            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int adminId = uid(request);
        String back;

        switch (request.getServletPath()) {

            case "/admin/restaurant/status":
                flash(request, adminService.setRestaurantStatus(
                        num(request, "restaurantId", 0), str(request, "newStatus")));
                back = "/admin/restaurants";
                break;

            case "/admin/user/status":
                flash(request, adminService.setUserStatus(adminId,
                        num(request, "userId", 0), str(request, "newStatus")));
                back = "/admin/users";
                break;

            case "/admin/order/cancel":
                flash(request, orderService.cancelByAdmin(adminId,
                        num(request, "orderId", 0), str(request, "reason")));
                back = "/admin/orders";
                break;

            case "/admin/category/add":
                flash(request, adminService.addFoodCategory(
                        str(request, "name"), str(request, "description")));
                back = "/admin/categories";
                break;

            case "/admin/category/update":
                flash(request, adminService.updateFoodCategory(num(request, "id", 0),
                        str(request, "name"), str(request, "description")));
                back = "/admin/categories";
                break;

            case "/admin/category/delete":
                flash(request, adminService.deleteFoodCategory(num(request, "id", 0)));
                back = "/admin/categories";
                break;

            case "/admin/cuisine/add":
                flash(request, adminService.addRestaurantCategory(str(request, "name")));
                back = "/admin/categories";
                break;

            case "/admin/cuisine/delete":
                flash(request, adminService.deleteRestaurantCategory(num(request, "id", 0)));
                back = "/admin/categories";
                break;

            case "/admin/coupon/add":
                flash(request, adminService.createCoupon(str(request, "code"),
                        str(request, "type"), str(request, "value"),
                        str(request, "minOrder"), str(request, "maxDiscount"),
                        str(request, "start"), str(request, "expiry")));
                back = "/admin/coupons";
                break;

            case "/admin/coupon/toggle":
                flash(request, adminService.setCouponActive(num(request, "id", 0),
                        "1".equals(request.getParameter("active"))));
                back = "/admin/coupons";
                break;

            case "/admin/refund/process":
                flash(request, adminService.processRefund(num(request, "id", 0)));
                back = "/admin/refunds";
                break;

            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
        }

        go(request, response, back);
    }
}
