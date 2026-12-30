<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Delivery History";
    List<Row> deliveries = (List<Row>) request.getAttribute("deliveries");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Delivery history</h1>
<p class="sub">Orders you have delivered.</p>

<% if (deliveries.isEmpty()) { %><div class="card"><p class="muted">No completed deliveries yet.</p></div><% } else { %>
<div class="tablewrap"><table>
    <tr><th>Order</th><th>Restaurant</th><th>Customer</th><th>Deliver to</th><th>Amount</th><th>Payment</th></tr>
    <% for (Row d : deliveries) { %>
    <tr><td>#<%= d.i("order_id") %><br><span class="muted"><%= d.dt("placed_at") %></span></td>
        <td><%= d.esc("restaurant_name") %></td><td><%= d.esc("customer_name") %></td>
        <td><%= d.esc("address_text") %></td><td><%= d.money("total_amount") %></td>
        <td><%= "COD".equals(d.s("payment_method")) ? "Cash collected" : "Prepaid" %></td></tr>
    <% } %>
</table></div>
<% } %>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
