package com.mealzy.service;

import java.util.List;

import com.mealzy.dao.CartItemDAO;
import com.mealzy.model.CartItem;

public class CartItemService {

    private CartItemDAO cartItemDAO = new CartItemDAO();

    public boolean addCartItem(CartItem item) {

        if (item == null) {
            return false;
        }

        if (item.getCartId() <= 0) {
            return false;
        }

        if (item.getFoodItemId() <= 0) {
            return false;
        }

        if (item.getQuantity() <= 0) {
            return false;
        }

        return cartItemDAO.addCartItem(item);
    }

    public List<CartItem> getCartItems(int cartId) {

        if (cartId <= 0) {
            return null;
        }

        return cartItemDAO.getCartItems(cartId);
    }

    public boolean updateQuantity(int cartItemId, int quantity) {

        if (cartItemId <= 0 || quantity <= 0) {
            return false;
        }

        return cartItemDAO.updateQuantity(cartItemId, quantity);
    }

    public boolean removeCartItem(int cartItemId) {

        if (cartItemId <= 0) {
            return false;
        }

        return cartItemDAO.removeCartItem(cartItemId);
    }
}
