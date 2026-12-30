<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Restaurant Orders";
    String tab = (String) request.getAttribute("tab");
    List<Row> orders = (List<Row>) request.getAttribute("orders");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Orders (<%= orders.size() %>)</h1>
<p class="sub">Accept new orders, prepare them, and hand them to delivery partners.</p>

<div class="tabs">
    <% for(String filter : new String[]{"all","delivered","cancelled"}) { %>
    <a class="<%= filter.equals(tab) ? "on" : "" %>" href="<%= ctx %>/owner/orders?tab=<%= filter %>"><%= Character.toUpperCase(filter.charAt(0))+filter.substring(1) %></a>
    <% } %>
    <a class="<%= "new".equals(tab) ? "on" : "" %>" href="<%= ctx %>/owner/orders?tab=new">New</a>
    <a class="<%= "active".equals(tab) ? "on" : "" %>" href="<%= ctx %>/owner/orders?tab=active">In progress</a>
    <a class="<%= "done".equals(tab) ? "on" : "" %>" href="<%= ctx %>/owner/orders?tab=done">Completed / Cancelled</a>
</div>

<% if (orders.isEmpty()) { %><div class="card"><p class="muted">No orders in this tab.</p></div><% } %>

<% for (Row o : orders) {
    List<Row> its = (List<Row>) o.get("items");
    String st = o.s("order_status"); %>
<div class="card">
    <div class="row" style="justify-content:space-between;">
        <div>
            <h3>Order #<%= o.i("order_id") %> &ndash; <%= o.esc("customer_name") %> (<%= o.esc("customer_phone") %>)</h3>
            <p class="muted"><%= o.dt("placed_at") %></p>
        </div>
        <span class="badge <%= HtmlUtil.badge(st) %>"><%= HtmlUtil.statusLabel(st) %></span>
    </div>
    <div style="margin:10px 0;">
        <% for (Row it : its) { %><div class="line-item"><span><%= it.i("quantity") %> &times; <%= it.esc("item_name") %></span><span><%= it.money("subtotal") %></span></div><% } %>
        <div class="line-item total"><span>Total</span><span><%= o.money("total_amount") %></span></div>
    </div>
    <p class="muted">Payment: <%= o.s("payment_method").equals("COD") ? "Cash on Delivery" : "Online (simulated)" %> &ndash; <%= HtmlUtil.statusLabel(o.s("payment_status")) %></p>
    <p class="muted">Deliver to: <%= o.esc("address_text") %></p>
    <% if (!o.s("special_instructions").isEmpty()) { %><p class="muted">Customer note: <%= o.esc("special_instructions") %></p><% } %>
    <% if (!o.s("partner_name").isEmpty()) { %><p class="muted">Delivery partner: <%= o.esc("partner_name") %> (<%= o.esc("partner_phone") %>, <%= o.esc("vehicle") %>)</p><% } %>
    <% if ("CANCELLED".equals(st)) { %><p class="muted">Reason: <%= o.esc("cancellation_reason") %></p><% } %>

    <div class="row" style="margin-top:12px;">
    <% if ("PENDING".equals(st)) { %>
        <form action="<%= ctx %>/owner/order/action" method="post"><input type="hidden" name="orderId" value="<%= o.i("order_id") %>"><input type="hidden" name="action" value="accept"><button class="btn green sm" type="submit">Accept</button></form>
        <form action="<%= ctx %>/owner/order/action" method="post" class="row"><input type="hidden" name="orderId" value="<%= o.i("order_id") %>"><input type="hidden" name="action" value="reject"><input type="text" name="reason" placeholder="Reason (optional)" style="width:200px;" maxlength="200"><button class="btn red sm" type="submit">Reject</button></form>
    <% } else if ("ACCEPTED".equals(st)) { %>
        <form action="<%= ctx %>/owner/order/action" method="post"><input type="hidden" name="orderId" value="<%= o.i("order_id") %>"><input type="hidden" name="action" value="preparing"><button class="btn sm" type="submit">Start preparing</button></form>
    <% } else if ("PREPARING".equals(st)) { %>
        <form action="<%= ctx %>/owner/order/action" method="post"><input type="hidden" name="orderId" value="<%= o.i("order_id") %>"><input type="hidden" name="action" value="ready"><button class="btn sm" type="submit">Mark ready for pickup</button></form>
    <% } else if ("READY_FOR_PICKUP".equals(st)) { %>
        <% if(o.s("partner_name").isEmpty()){
            List<Row> riders=(List<Row>)request.getAttribute("riders"); %>
        <div style="width:100%;padding:16px;background:#fff5e9;border-radius:16px">
        <strong>Assign a delivery partner</strong>
        <% if(riders==null || riders.isEmpty()){ %>
          <p>No riders available in your city. <a href="?tab=active">Refresh list</a></p>
        <% }else{ %>
          <p class="muted">Choose an available rider in your city or leave this order open for pickup.</p>
          <form class="row" action="<%=ctx%>/owner/order/action" method="post">
          <input type="hidden" name="orderId" value="<%=o.i("order_id")%>">
          <input type="hidden" name="action" value="assign">
          <select name="partnerId" required aria-label="Delivery partner for order <%=o.i("order_id")%>" style="width:min(100%,320px)">
          <option value="">Choose a rider</option>
          <% for(Row rider:riders){ %><option value="<%=rider.i("partner_id")%>"><%=rider.esc("full_name")%> · <%=rider.esc("vehicle_type")%> · <%=rider.esc("current_city")%></option><% } %>
          </select><button class="btn sm" type="submit">Assign partner</button></form>
        <% } %></div>
        <% }else{ %><span class="muted">Assigned · Awaiting pickup</span><% } %>
    <% } %>
    </div>
</div>
<% } %>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
