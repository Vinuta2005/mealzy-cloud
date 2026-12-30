<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Refunds";
    List<Row> refunds = (List<Row>) request.getAttribute("refunds");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Refunds</h1>
<p class="sub">Refunds for cancelled orders that were paid online. Processing is simulated (no real money moves).</p>

<div class="tablewrap"><table>
    <tr><th>Refund</th><th>Order</th><th>Customer</th><th>Amount</th><th>Reason</th><th>Status</th><th></th></tr>
    <% if (refunds.isEmpty()) { %><tr><td colspan="7" class="muted">No refunds yet.</td></tr><% } %>
    <% for (Row r : refunds) { String st = r.s("refund_status"); %>
    <tr><td>#<%= r.i("refund_id") %><br><span class="muted"><%= r.dt("refund_date") %></span></td>
        <td>#<%= r.i("order_id") %></td><td><%= r.esc("customer_name") %></td><td><%= r.money("refund_amount") %></td>
        <td><%= r.esc("refund_reason") %></td>
        <td><span class="badge <%= HtmlUtil.badge(st) %>"><%= HtmlUtil.statusLabel(st) %></span></td>
        <td><% if ("PENDING".equals(st)) { %><form action="<%= ctx %>/admin/refund/process" method="post">
            <input type="hidden" name="id" value="<%= r.i("refund_id") %>"><button class="btn sm green" type="submit">Process refund</button></form><% } %></td></tr>
    <% } %>
</table></div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
