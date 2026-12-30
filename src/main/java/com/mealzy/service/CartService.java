package com.mealzy.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.dao.CartDAO;
import com.mealzy.dao.Row;
import com.mealzy.model.Cart;
import com.mealzy.util.Constants;
import com.mealzy.util.Result;

public class CartService {

    private CartDAO cartDAO = new CartDAO();

    public boolean createCart(Cart cart) {

        if (cart == null) {
            return false;
        }

        if (cart.getUserId() <= 0) {
            return false;
        }

        if (cart.getRestaurantId() <= 0) {
            return false;
        }

        return cartDAO.createCart(cart);
    }

    public Cart getActiveCart(int userId) {

        if (userId <= 0) {
            return null;
        }

        return cartDAO.getActiveCart(userId);
    }

    // Result.message is "OTHER_RESTAURANT" when the cart has another restaurant's food
    public Result addItem(int userId, int foodItemId, int qty, boolean replace) {

        if (foodItemId <= 0 || qty < 1 || qty > Constants.MAX_ITEM_QTY) {
            return Result.fail("Please choose a quantity from 1 to "
                    + Constants.MAX_ITEM_QTY + ".");
        }

        String code = cartDAO.addToCart(userId, foodItemId, qty, replace);

        switch (code) {
            case "OK":
                return Result.ok("Added to your cart.");
            case "OTHER_RESTAURANT":
                return Result.fail("OTHER_RESTAURANT");
            case "UNAVAILABLE":
                return Result.fail("Sorry, this item is unavailable or the restaurant is closed.");
            default:
                return Result.fail("Could not add the item. Please try again.");
        }
    }

    public List<Row> getLines(int cartId) {
        return cartId <= 0 ? new ArrayList<Row>() : cartDAO.getCartLines(cartId);
    }

    public boolean updateQuantity(int userId, int cartItemId, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        return cartDAO.updateQuantityForUser(userId, cartItemId,
                Math.min(quantity, Constants.MAX_ITEM_QTY));
    }

    public boolean removeItem(int userId, int cartItemId) {
        return cartDAO.removeItemForUser(userId, cartItemId);
    }

    public boolean decrement(int userId,int foodId){
        return cartDAO.decrement(userId,foodId);
    }

    public void clearCart(int userId) {
        cartDAO.clearCart(userId);
    }

    public static BigDecimal subtotal(List<Row> lines) {

        BigDecimal total = BigDecimal.ZERO;

        for (Row line : lines) {
            total = total.add(line.d("price")
                    .multiply(BigDecimal.valueOf(line.i("quantity"))));
        }

        return total;
    }
}
