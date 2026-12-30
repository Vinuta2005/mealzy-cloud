<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "My Cart";
    List<Row> lines = (List<Row>) request.getAttribute("lines");
    BigDecimal subtotal = (BigDecimal) request.getAttribute("subtotal");
    String restaurantName = (String) request.getAttribute("restaurantName");
    int conflictItem = (Integer) request.getAttribute("conflictItem");
    int conflictQty = (Integer) request.getAttribute("conflictQty");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="cart-page"><h1>My cart</h1>

<% if (conflictItem > 0) { %>
    <div class="notice">
        <b>Your cart already has food from another restaurant.</b><br>
        A cart can only hold items from one restaurant. Start a new cart with the item you just picked?
        <form action="<%= ctx %>/customer/cart/add" method="post" class="row" style="margin-top:10px;">
            <input type="hidden" name="foodItemId" value="<%= conflictItem %>">
            <input type="hidden" name="quantity" value="<%= conflictQty %>">
            <input type="hidden" name="replace" value="1">
            <button class="btn sm" type="submit">Yes, start a new cart</button>
            <a class="btn sm line" href="<%= ctx %>/customer/cart">No, keep my cart</a>
        </form>
    </div>
<% } %>

<% if (lines.isEmpty()) { %>
    <div class="card"><p>Your cart is empty.</p><br><a class="btn" href="<%= ctx %>/index.jsp">Browse restaurants</a></div>
<% } else { %>
    <p class="sub">Ordering from <b><%= HtmlUtil.escape(restaurantName) %></b></p>

    <div class="tablewrap">
    <table>
        <tr><th>Item</th><th>Price</th><th>Quantity</th><th>Total</th><th></th></tr>
        <% for (Row line : lines) { %>
        <tr>
            <td><%= line.esc("item_name") %>
                <% if (!line.b("is_available")) { %><br><span class="badge b-red">No longer available</span><% } %></td>
            <td class="unit-cost"><%= line.money("price") %></td>
            <td>
                <form action="<%= ctx %>/customer/cart/update" method="post" class="row">
                    <input type="hidden" name="cartItemId" value="<%= line.i("cart_item_id") %>">
                    <span data-step="<%=line.i("food_item_id")%>"></span>
                    <input type="number" name="quantity" class="qty" min="1" value="<%= line.i("quantity") %>">
                    <button class="btn sm line" type="submit">Update</button>
                </form>
            </td>
            <td data-line><%= line.money("line_total") %></td>
            <td>
                <form action="<%= ctx %>/customer/cart/remove" method="post">
                    <input type="hidden" name="cartItemId" value="<%= line.i("cart_item_id") %>">
                    <button class="btn sm red" type="submit">Remove</button>
                </form>
            </td>
        </tr>
        <% } %>
    </table>
    </div>

    <div class="card">
        <p class="total">Subtotal: <%= HtmlUtil.money(subtotal) %></p>
        <p class="muted">Delivery fee and coupons are added at checkout. Use Remove to take an item out of your cart.</p>
        <div class="row" style="margin-top:14px;">
            <a class="btn" href="<%= ctx %>/customer/checkout">Proceed to checkout</a>
            <form action="<%= ctx %>/customer/cart/clear" method="post"><button class="btn gray" type="submit">Clear cart</button></form>
        </div>
    </div>
<% } %>

</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
