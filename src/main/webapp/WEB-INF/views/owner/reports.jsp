<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Reports";
    Row stats = (Row) request.getAttribute("stats");
    List<Row> topItems = (List<Row>) request.getAttribute("topItems");
    List<Row> reviews = (List<Row>) request.getAttribute("reviews");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Reports &amp; Reviews</h1>
<p class="sub">Select a card to see the orders or reviews behind it.</p>

<div class="report-links">
    <a class="stat" href="<%= ctx %>/owner/orders?tab=all"><b><%= stats.i("total_orders") %></b><span>Total orders</span></a>
    <a class="stat" href="<%= ctx %>/owner/orders?tab=delivered"><b><%= stats.i("delivered") %></b><span>Delivered</span></a>
    <a class="stat" href="<%= ctx %>/owner/orders?tab=cancelled"><b><%= stats.i("cancelled") %></b><span>Cancelled</span></a>
    <a class="stat" href="<%= ctx %>/owner/orders?tab=delivered"><b><%= stats.money("revenue") %></b><span>Revenue (delivered orders)</span></a>
    <a class="stat" href="#reviews"><b><%= stats.i("review_count") > 0 ? String.format("%.1f", stats.d("avg_rating")) : "-" %></b><span>Average rating (<%= stats.i("review_count") %> reviews)</span></a>
</div>

<h2>Top selling items</h2>
<% if (topItems.isEmpty()) { %><p class="muted">No delivered orders yet.</p><% } else { %>
<div class="tablewrap"><table><tr><th>Item</th><th>Quantity sold</th></tr>
    <% for (Row t : topItems) { %><tr><td><%= t.esc("item_name") %></td><td><%= t.i("qty") %></td></tr><% } %>
</table></div>
<% } %>

<h2 id="reviews">Customer reviews</h2>
<% if (reviews.isEmpty()) { %><p class="muted">No reviews yet.</p><% } %>
<% for (Row rv : reviews) { %>
    <div class="card" style="padding:14px 18px;margin-bottom:12px;">
        <span class="stars"><%= HtmlUtil.stars(rv.i("rating")) %></span> <b><%= rv.esc("full_name") %></b> <span class="muted"><%= rv.dt("created_at") %></span>
        <p><%= rv.esc("review_comment") %></p>
    </div>
<% } %>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
