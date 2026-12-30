<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Checkout";
    List<Row> lines = (List<Row>) request.getAttribute("lines");
    List<Row> addresses = (List<Row>) request.getAttribute("addresses");
    BigDecimal subtotal = (BigDecimal) request.getAttribute("subtotal");
    BigDecimal discount = (BigDecimal) request.getAttribute("discount");
    BigDecimal deliveryFee = (BigDecimal) request.getAttribute("deliveryFee");
    BigDecimal total = (BigDecimal) request.getAttribute("total");
    String couponCode = (String) request.getAttribute("couponCode");
    String couponError = (String) request.getAttribute("couponError");
    boolean couponApplied = (Boolean) request.getAttribute("couponApplied");
    int selectedAddress = (Integer) request.getAttribute("selectedAddress");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Checkout</h1>
<p class="sub">Choose where to deliver and how to pay.</p>

<div class="grid2">
<div>
    <div class="card">
        <h2>Delivery address</h2>
        <% if (addresses.isEmpty()) { %>
            <p>You have no saved address yet.</p><br>
            <a class="btn" href="<%= ctx %>/customer/addresses">Add an address</a>
        <% } else { %>
            <a class="btn sm line" href="<%= ctx %>/customer/addresses">Manage addresses</a>
        <% } %>
    </div>

    <div class="card">
        <h2>Have a coupon?</h2>
        <form action="<%= ctx %>/customer/checkout" method="get" class="row">
            <input type="text" name="couponCode" value="<%= HtmlUtil.escape(couponCode) %>" placeholder="Enter coupon code" style="max-width:240px;">
            <button class="btn sm line" type="submit">Apply</button>
        </form>
        <% if (couponError != null) { %><p style="color:#c62828;margin-top:8px;"><%= HtmlUtil.escape(couponError) %></p><% } %>
        <% if (couponApplied) { %><p style="color:#168b47;margin-top:8px;">Coupon applied! You save <%= HtmlUtil.money(discount) %>.</p><% } %>
    </div>

    <% if (!addresses.isEmpty()) { %>
    <form action="<%= ctx %>/customer/checkout" method="post">
        <input type="hidden" name="couponCode" value="<%= couponError == null ? HtmlUtil.escape(couponCode) : "" %>">

        <div class="card">
            <h2>Select address</h2>
            <% for (Row a : addresses) {
                boolean pick = selectedAddress > 0 ? selectedAddress == a.i("address_id") : a.b("is_default"); %>
                <label style="font-weight:400;">
                    <input type="radio" name="addressId" value="<%= a.i("address_id") %>" <%= pick ? "checked" : "" %> required>
                    <b><%= a.esc("address_type") %></b> &ndash;
                    <%= a.esc("house_no") %> <%= a.esc("street") %>, <%= a.esc("landmark") %> <%= a.esc("city") %>, <%= a.esc("state") %> <%= a.esc("pincode") %>
                </label>
            <% } %>
        </div>

        <div class="card">
            <h2>Payment method</h2>
            <label style="font-weight:400;"><input type="radio" name="paymentMethod" value="COD" checked> Cash on Delivery</label>
            <label style="font-weight:400;"><input type="radio" name="paymentMethod" value="ONLINE"> Online payment <span class="muted">(simulated &ndash; no real money is charged)</span></label>
            <label for="instructions">Special instructions (optional)</label>
            <textarea id="instructions" name="instructions" maxlength="500" placeholder="e.g. Less spicy, ring the bell"></textarea>
        </div>

        <button class="btn" type="submit">Place order &ndash; <%= HtmlUtil.money(total) %></button>
    </form>
    <% } %>
</div>

<div class="card">
    <h2>Order summary</h2>
    <% for (Row line : lines) { %>
        <div class="line-item"><span><%= line.i("quantity") %> &times; <%= line.esc("item_name") %></span><span><%= line.money("line_total") %></span></div>
    <% } %>
    <div class="line-item"><span>Subtotal</span><span><%= HtmlUtil.money(subtotal) %></span></div>
    <% if (discount.signum() > 0) { %><div class="line-item"><span>Coupon discount</span><span>&minus;<%= HtmlUtil.money(discount) %></span></div><% } %>
    <div class="line-item"><span>Delivery fee</span><span><%= HtmlUtil.money(deliveryFee) %></span></div>
    <div class="line-item total"><span>Total</span><span><%= HtmlUtil.money(total) %></span></div>
</div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
