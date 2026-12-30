package com.mealzy.servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.dao.DaoUtil;
import com.mealzy.dao.Row;
import com.mealzy.model.Cart;
import com.mealzy.service.CartService;
import com.mealzy.util.Constants;
import com.mealzy.util.Result;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/customer/cart", "/customer/cart/add",
        "/customer/cart/state", "/customer/cart/update", "/customer/cart/remove", "/customer/cart/clear"})
public class CartServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private CartService cartService = new CartService();

    @Override
    protected int requiredRole() {
        return Constants.ROLE_CUSTOMER;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if(request.getServletPath().endsWith("/state")){state(response,uid(request));return;}
        Cart cart = cartService.getActiveCart(uid(request));

        List<Row> lines = new ArrayList<>();
        String restaurantName = "";

        if (cart != null) {
            lines = cartService.getLines(cart.getCartId());
            Row r = DaoUtil.one("SELECT restaurant_name FROM restaurants "
                    + "WHERE restaurant_id = ?", cart.getRestaurantId());
            restaurantName = r == null ? "" : r.s("restaurant_name");
        }

        request.setAttribute("lines", lines);
        request.setAttribute("restaurantName", restaurantName);
        request.setAttribute("subtotal", CartService.subtotal(lines));
        request.setAttribute("conflictItem", num(request, "conflict", 0));
        request.setAttribute("conflictQty", num(request, "qty", 1));

        view(request, response, "customer/cart");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int userId = uid(request);
        String path = request.getServletPath();

        if(path.endsWith("/state")){
            int food=num(request,"foodItemId",0), delta=num(request,"delta",0);
            if(food<=0 || (delta!=1 && delta!=-1)){response.sendError(400);return;}
            if(delta==1){
                Result result=cartService.addItem(userId,food,1,false);
                if(!result.success){
                    response.setStatus("OTHER_RESTAURANT".equals(result.message)?409:422);
                    return;
                }
            }else if(!cartService.decrement(userId,food)){response.setStatus(422);return;}
            state(response,userId);
            return;
        }
        if ("/customer/cart/add".equals(path)) {

            int foodItemId = num(request, "foodItemId", 0);
            int qty = num(request, "quantity", 1);
            int restaurantId = num(request, "restaurantId", 0);
            boolean replace = "1".equals(request.getParameter("replace"));

            Result result = cartService.addItem(userId, foodItemId, qty, replace);

            if (!result.success && "OTHER_RESTAURANT".equals(result.message)) {
                go(request, response, "/customer/cart?conflict=" + foodItemId
                        + "&qty=" + qty);
                return;
            }

            flash(request, result);

            if (result.success && restaurantId > 0) {
                go(request, response, "/restaurant?id=" + restaurantId);
            } else if (restaurantId > 0) {
                go(request, response, "/restaurant?id=" + restaurantId);
            } else {
                go(request, response, "/customer/cart");
            }
            return;
        }

        if ("/customer/cart/update".equals(path)) {
            cartService.updateQuantity(userId, num(request, "cartItemId", 0),
                    num(request, "quantity", 1));
        } else if ("/customer/cart/remove".equals(path)) {
            cartService.removeItem(userId, num(request, "cartItemId", 0));
        } else if ("/customer/cart/clear".equals(path)) {
            cartService.clearCart(userId);
            flash(request, true, "Your cart was cleared.");
        }

        go(request, response, "/customer/cart");
    }

    private void state(HttpServletResponse response,int uid)throws IOException{
        Cart cart=cartService.getActiveCart(uid);
        List<Row> rows=cart==null?List.of():cartService.getLines(cart.getCartId());
        java.util.StringJoiner json=new java.util.StringJoiner(",","[","]");
        for(Row row:rows)json.add("["+row.i("food_item_id")+","+row.i("quantity")+","+row.d("price").toPlainString()+"]");
        response.setContentType("application/json");
        response.getWriter().print(json);
    }
}
