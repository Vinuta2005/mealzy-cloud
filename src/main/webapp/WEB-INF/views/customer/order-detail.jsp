<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.util.HtmlUtil" %>
<%
    Row order = (Row) request.getAttribute("order");
    String pageTitle = "Order #" + order.i("order_id");
    List<Row> its = (List<Row>) order.get("items");
    String status = order.s("order_status");
    String[] steps = {"PENDING", "ACCEPTED", "PREPARING", "READY_FOR_PICKUP", "PICKED_UP", "OUT_FOR_DELIVERY", "DELIVERED"};
    int current = Arrays.asList(steps).indexOf(status);
    boolean cancelled = "CANCELLED".equals(status);
    boolean finished = cancelled || "DELIVERED".equals(status);
    boolean unpaidOnline = "ONLINE".equals(order.s("payment_method")) && "PENDING".equals(status) && !"SUCCESS".equals(order.s("payment_status"));
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Order #<%= order.i("order_id") %></h1>
<p class="sub"><%= order.esc("restaurant_name") %> &bull; <%= order.dt("placed_at") %></p>

<% if (cancelled) { %>
    <div class="notice" style="border-left-color:#c62828;background:#ffe5e5;color:#c62828;">
        <b>This order was cancelled.</b> <%= order.esc("cancellation_reason") %>
    </div>
<% } else { %>
    <div class="timeline">
        <% for (int i = 0; i < steps.length; i++) { %>
            <div class="<%= i < current ? "done" : i == current ? "now" : "" %>"><%= HtmlUtil.statusLabel(steps[i]) %></div>
        <% } %>
    </div>
<% } %>

<% if ("OUT_FOR_DELIVERY".equals(status)) { %><div class="model bike" data-model="motorcycle"></div><div data-ride="customer" data-id="<%=order.i("order_id")%>"></div><% } %>
<% if (unpaidOnline) { %>
    <div class="notice">Payment is not complete. The restaurant will only see this order after payment.
        <a class="btn sm" href="<%= ctx %>/customer/pay?orderId=<%= order.i("order_id") %>">Pay now</a></div>
<% } %>

<div class="grid2">
<div>
    <div class="card">
        <h2>Items</h2>
        <% for (Row it : its) { %>
            <div class="line-item"><span><%= it.i("quantity") %> &times; <%= it.esc("item_name") %></span><span><%= it.money("subtotal") %></span></div>
        <% } %>
        <% if (order.d("discount_amount").signum() > 0) { %><div class="line-item"><span>Coupon discount</span><span>&minus;<%= order.money("discount_amount") %></span></div><% } %>
        <div class="line-item total"><span>Total (incl. delivery fee)</span><span><%= order.money("total_amount") %></span></div>
        <p class="muted" style="margin-top:8px;">Payment: <%= order.s("payment_method").equals("COD") ? "Cash on Delivery" : "Online (simulated)" %>
            &ndash; <span class="badge <%= HtmlUtil.badge(order.s("payment_status")) %>"><%= HtmlUtil.statusLabel(order.s("payment_status")) %></span></p>
    </div>

    <% if ("DELIVERED".equals(status)) { %>
    <div class="card">
        <h2>Rate this order</h2>
        <% if (order.i("reviewed") > 0) { %>
            <p class="muted">Thank you, you have already reviewed this order.</p>
        <% } else { %>
            <form action="<%= ctx %>/customer/order/review" method="post">
                <input type="hidden" name="orderId" value="<%= order.i("order_id") %>">
                <label for="rating">Rating</label>
                <select id="rating" name="rating" required>
                    <option value="5">5 &ndash; Excellent</option><option value="4">4 &ndash; Good</option>
                    <option value="3">3 &ndash; Okay</option><option value="2">2 &ndash; Poor</option><option value="1">1 &ndash; Bad</option>
                </select>
                <label for="comment">Comment (optional)</label>
                <textarea id="comment" name="comment" maxlength="500"></textarea>
                <br><button class="btn" type="submit">Submit review</button>
            </form>
        <% } %>
    </div>
    <% } %>
</div>

<div>
    <div class="card">
        <h2>Delivery</h2>
        <p><%= order.esc("address_text") %></p>
        <% if (!order.s("special_instructions").isEmpty()) { %><p class="muted">Note: <%= order.esc("special_instructions") %></p><% } %>
        <br>
        <% if (!order.s("partner_name").isEmpty()) { %>
            <p><b>Delivery partner:</b> <%= order.esc("partner_name") %><br>
               <span class="muted"><%= order.esc("partner_phone") %> &bull; <%= order.esc("vehicle") %></span></p>
        <% } else if (!finished) { %>
            <p class="muted">A delivery partner will be assigned once your food is ready.</p>
        <% } %>
    </div>

    <% if ("PENDING".equals(status)) { %>
    <div class="card">
        <h2>Cancel order</h2>
        <form action="<%= ctx %>/customer/order/cancel" method="post" onsubmit="return confirm('Cancel this order?');">
            <input type="hidden" name="orderId" value="<%= order.i("order_id") %>">
            <label for="reason">Reason (optional)</label>
            <input id="reason" type="text" name="reason" maxlength="200">
            <br><button class="btn red" type="submit">Cancel order</button>
        </form>
    </div>
    <% } %>
</div>
</div>

<% if (!finished) { %><script>setTimeout(function () { location.reload(); }, 30000);</script><% } %>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
