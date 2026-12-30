package com.mealzy.servlet;

import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

import com.mealzy.model.Restaurant;
import com.mealzy.service.OrderService;
import com.mealzy.service.RestaurantCategoryService;
import com.mealzy.service.RestaurantService;
import com.mealzy.service.ReviewService;
import com.mealzy.util.Constants;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Restaurant owner: dashboard, orders, restaurant editing, reports.
// (Menu management is done by the existing servlets.)
@WebServlet(urlPatterns = {"/owner/dashboard", "/owner/orders", "/owner/order/action",
        "/owner/restaurant", "/owner/restaurant/toggle", "/owner/reports"})
public class OwnerServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private RestaurantService restaurantService = new RestaurantService();
    private OrderService orderService = new OrderService();
    private ReviewService reviewService = new ReviewService();
    private RestaurantCategoryService cuisineService = new RestaurantCategoryService();

    @Override
    protected int requiredRole() {
        return Constants.ROLE_OWNER;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Restaurant restaurant = restaurantService.getRestaurantByOwnerId(uid(request));

        if (restaurant == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "No restaurant is linked to this account.");
            return;
        }

        int restaurantId = restaurant.getRestaurantId();
        request.setAttribute("restaurant", restaurant);

        switch (request.getServletPath()) {

            case "/owner/dashboard":
                request.setAttribute("stats", orderService.ownerStats(restaurantId));
                view(request, response, "owner/dashboard");
                break;

            case "/owner/orders":
                String tab = str(request, "tab");
                if (!java.util.Arrays.asList("active","done","all","delivered","cancelled").contains(tab)) {
                    tab = "new";
                }
                request.setAttribute("tab", tab);
                if("active".equals(tab) || "all".equals(tab))request.setAttribute("riders",new com.mealzy.dao.DeliveryDAO().availableFor(restaurantId));
                request.setAttribute("orders", orderService.getOwnerOrders(restaurantId, tab));
                view(request, response, "owner/orders");
                break;

            case "/owner/restaurant":
                request.setAttribute("cuisines", cuisineService.getAllCategories());
                request.setAttribute("selectedIds",
                        restaurantService.getCategoryIds(restaurantId));
                view(request, response, "owner/restaurant-edit");
                break;

            case "/owner/reports":
                request.setAttribute("stats", orderService.ownerStats(restaurantId));
                request.setAttribute("topItems", orderService.topItems(restaurantId));
                request.setAttribute("reviews", reviewService.getReviewViews(restaurantId));
                view(request, response, "owner/reports");
                break;

            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int ownerId = uid(request);
        Restaurant restaurant = restaurantService.getRestaurantByOwnerId(ownerId);

        if (restaurant == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        int restaurantId = restaurant.getRestaurantId();

        switch (request.getServletPath()) {

            case "/owner/order/action":
                String action = str(request, "action");
                if("assign".equals(action)){
                    boolean ok=new com.mealzy.dao.DeliveryDAO().assignReady(restaurantId,num(request,"orderId",0),num(request,"partnerId",0));
                    flash(request,ok,ok?"Delivery partner assigned.":"Order or rider unavailable. Check the updated list.");
                    go(request,response,"/owner/orders?tab=active");
                    break;
                }
                flash(request, orderService.ownerAction(restaurantId, ownerId,
                        num(request, "orderId", 0), action, str(request, "reason")));
                go(request, response, "/owner/orders?tab="
                        + ("reject".equals(action) ? "done" : "active"));
                break;

            case "/owner/restaurant/toggle":
                boolean open = "1".equals(request.getParameter("open"));
                restaurantService.setOpen(restaurantId, ownerId, open);
                flash(request, true, open ? "Your restaurant is now OPEN for orders."
                        : "Your restaurant is now CLOSED.");
                go(request, response, "/owner/dashboard");
                break;

            case "/owner/restaurant":
                Restaurant r = new Restaurant();
                r.setRestaurantId(restaurantId);
                r.setRestaurantName(str(request, "restaurantName"));
                r.setDescription(str(request, "description"));
                r.setPhone(str(request, "phone"));
                r.setEmail(str(request, "email"));
                r.setAddress(str(request, "address"));
                r.setCity(str(request, "city"));
                r.setState(str(request, "state"));
                r.setPincode(str(request, "pincode"));

                flash(request, restaurantService.updateRestaurant(r, ownerId,
                        parseIds(request.getParameterValues("categoryId"))));
                go(request, response, "/owner/restaurant");
                break;

            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private int[] parseIds(String[] values) {

        List<Integer> ids = new ArrayList<>();

        if (values != null) {
            for (String v : values) {
                try {
                    ids.add(Integer.parseInt(v.trim()));
                } catch (NumberFormatException e) {
                    // ignore invalid value
                }
            }
        }

        int[] result = new int[ids.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = ids.get(i);
        }
        return result;
    }
}
