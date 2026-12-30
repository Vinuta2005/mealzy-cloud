<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Coupons";
    List<Row> coupons = (List<Row>) request.getAttribute("coupons");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Coupons</h1>
<p class="sub">Discount codes customers can use at checkout.</p>

<div class="card">
    <h2>Create coupon</h2>
    <form action="<%= ctx %>/admin/coupon/add" method="post">
        <div class="form-grid">
            <div><label for="code">Code (letters/digits)</label><input id="code" type="text" name="code" required maxlength="30"></div>
            <div><label for="type">Type</label><select id="type" name="type"><option value="PERCENTAGE">Percentage (%)</option><option value="FIXED">Fixed amount (&#8377;)</option></select></div>
            <div><label for="value">Discount value</label><input id="value" type="number" name="value" min="0.01" step="0.01" required></div>
            <div><label for="minOrder">Minimum order amount</label><input id="minOrder" type="number" name="minOrder" min="0" step="0.01" value="0"></div>
            <div><label for="maxDiscount">Maximum discount (optional)</label><input id="maxDiscount" type="number" name="maxDiscount" min="0" step="0.01"></div>
            <div></div>
            <div><label for="start">Start date</label><input id="start" type="date" name="start" required></div>
            <div><label for="expiry">Expiry date</label><input id="expiry" type="date" name="expiry" required></div>
        </div>
        <br><button class="btn" type="submit">Create coupon</button>
    </form>
</div>

<div class="tablewrap"><table>
    <tr><th>Code</th><th>Discount</th><th>Min order</th><th>Max discount</th><th>Valid</th><th>Status</th><th></th></tr>
    <% for (Row c : coupons) { boolean on = c.b("is_active"); %>
    <tr><td><b><%= c.esc("coupon_code") %></b></td>
        <td><%= "PERCENTAGE".equals(c.s("discount_type")) ? c.d("discount_value").stripTrailingZeros().toPlainString() + "%" : c.money("discount_value") %></td>
        <td><%= c.money("minimum_order_amount") %></td>
        <td><%= c.get("maximum_discount") == null ? "-" : c.money("maximum_discount") %></td>
        <td><%= c.s("start_date") %> to <%= c.s("expiry_date") %></td>
        <td><span class="badge <%= on ? "b-green" : "b-gray" %>"><%= on ? "Active" : "Inactive" %></span></td>
        <td><form action="<%= ctx %>/admin/coupon/toggle" method="post">
            <input type="hidden" name="id" value="<%= c.i("coupon_id") %>"><input type="hidden" name="active" value="<%= on ? "0" : "1" %>">
            <button class="btn sm <%= on ? "gray" : "green" %>" type="submit"><%= on ? "Deactivate" : "Activate" %></button></form></td></tr>
    <% } %>
</table></div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
