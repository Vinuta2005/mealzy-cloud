<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "All Orders";
    List<Row> orders = (List<Row>) request.getAttribute("orders");
    String filter = (String) request.getAttribute("filter");
    String[] statuses = {"PENDING","ACCEPTED","PREPARING","READY_FOR_PICKUP","PICKED_UP","OUT_FOR_DELIVERY","DELIVERED","CANCELLED"};
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Orders</h1>
<p class="sub">All orders on the platform. You can cancel orders that are not yet ready for pickup.</p>

<div class="tabs">
    <a class="<%= filter.isEmpty() ? "on" : "" %>" href="<%= ctx %>/admin/orders">All</a>
    <% for (String st : statuses) { %><a class="<%= st.equals(filter) ? "on" : "" %>" href="<%= ctx %>/admin/orders?status=<%= st %>"><%= HtmlUtil.statusLabel(st) %></a><% } %>
</div>

<div class="tablewrap"><table>
    <tr><th>Order</th><th>Restaurant</th><th>Customer</th><th>Items</th><th>Total</th><th>Payment</th><th>Status</th><th></th></tr>
    <% if (orders.isEmpty()) { %><tr><td colspan="8" class="muted">No orders found.</td></tr><% } %>
    <% for (Row o : orders) { String st = o.s("order_status"); List<Row> its = (List<Row>) o.get("items"); %>
    <tr>
        <td>#<%= o.i("order_id") %><br><span class="muted"><%= o.dt("placed_at") %></span></td>
        <td><%= o.esc("restaurant_name") %></td>
        <td><%= o.esc("customer_name") %><br><span class="muted"><%= o.esc("customer_phone") %></span></td>
        <td><% for (Row it : its) { %><%= it.i("quantity") %> &times; <%= it.esc("item_name") %><br><% } %></td>
        <td><%= o.money("total_amount") %></td>
        <td><%= "COD".equals(o.s("payment_method")) ? "COD" : "Online" %><br><span class="badge <%= HtmlUtil.badge(o.s("payment_status")) %>"><%= HtmlUtil.statusLabel(o.s("payment_status")) %></span></td>
        <td><span class="badge <%= HtmlUtil.badge(st) %>"><%= HtmlUtil.statusLabel(st) %></span>
            <% if (!o.s("partner_name").isEmpty()) { %><br><span class="muted">Partner: <%= o.esc("partner_name") %></span><% } %></td>
        <td>
            <% if ("PENDING".equals(st) || "ACCEPTED".equals(st) || "PREPARING".equals(st)) { %>
            <form action="<%= ctx %>/admin/order/cancel" method="post" onsubmit="return confirm('Cancel order #<%= o.i("order_id") %>?');">
                <input type="hidden" name="orderId" value="<%= o.i("order_id") %>">
                <input type="text" name="reason" placeholder="Reason" maxlength="200" style="width:130px;margin-bottom:4px;">
                <button class="btn sm red" type="submit">Cancel</button>
            </form>
            <% } %>
        </td>
    </tr>
    <% } %>
</table></div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
