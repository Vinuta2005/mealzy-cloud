<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "My Orders";
    List<Row> orders = (List<Row>) request.getAttribute("orders");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>My Orders</h1>
<p class="sub">Your order history and live status.</p>

<% if (orders.isEmpty()) { %>
    <div class="card"><p>You have not placed any orders yet.</p><br><a class="btn" href="<%= ctx %>/index.jsp">Order food</a></div>
<% } %>

<% for (Row o : orders) {
    List<Row> its = (List<Row>) o.get("items"); %>
    <div class="card">
        <div class="row" style="justify-content:space-between;">
            <div>
                <h3>Order #<%= o.i("order_id") %> &ndash; <%= o.esc("restaurant_name") %></h3>
                <p class="muted"><%= o.dt("placed_at") %></p>
            </div>
            <span class="badge <%= HtmlUtil.badge(o.s("order_status")) %>"><%= HtmlUtil.statusLabel(o.s("order_status")) %></span>
        </div>
        <p style="margin:8px 0;" class="muted">
            <% for (int i = 0; i < its.size(); i++) { %><%= i > 0 ? ", " : "" %><%= its.get(i).i("quantity") %> &times; <%= its.get(i).esc("item_name") %><% } %>
        </p>
        <div class="row" style="justify-content:space-between;">
            <b><%= o.money("total_amount") %></b>
            <span class="muted"><%= o.s("payment_method").equals("COD") ? "Cash on Delivery" : "Online (simulated)" %></span>
            <a class="btn sm" href="<%= ctx %>/customer/order?id=<%= o.i("order_id") %>">View / Track</a>
        </div>
    </div>
<% } %>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
