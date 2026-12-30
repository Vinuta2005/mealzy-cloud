package com.mealzy.util;

import java.math.BigDecimal;

public final class Constants {

    private Constants() {
    }

    // Role IDs (table: roles)
    public static final int ROLE_CUSTOMER = 1;
    public static final int ROLE_OWNER = 2;
    public static final int ROLE_DELIVERY = 3;
    public static final int ROLE_ADMIN = 4;

    // Flat delivery fee added to every order
    public static final BigDecimal DELIVERY_FEE = new BigDecimal("30.00");

    // Maximum quantity of one food item in a cart
    public static final int MAX_ITEM_QTY = Integer.MAX_VALUE;
}
