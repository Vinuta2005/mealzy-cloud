<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Admin Dashboard";
    Row s = (Row) request.getAttribute("stats");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Admin Dashboard</h1>
<p class="sub">Overview of the whole Mealzy platform.</p>

<% if (s.i("restPending") > 0) { %><div class="notice"><%= s.i("restPending") %> restaurant(s) waiting for approval. <a href="<%= ctx %>/admin/restaurants?status=PENDING">Review now</a></div><% } %>
<% if (s.i("pendingRefunds") > 0) { %><div class="notice"><%= s.i("pendingRefunds") %> refund(s) waiting to be processed. <a href="<%= ctx %>/admin/refunds">Open refunds</a></div><% } %>

<div class="grid">
    <div class="stat"><b><%= s.i("customers") %></b><span>Customers</span></div>
    <div class="stat"><b><%= s.i("owners") %></b><span>Restaurant owners</span></div>
    <div class="stat"><b><%= s.i("partners") %></b><span>Delivery partners</span></div>
    <div class="stat"><b><%= s.i("restApproved") %></b><span>Approved restaurants</span></div>
    <div class="stat"><b><%= s.i("restPending") %></b><span>Pending restaurants</span></div>
    <div class="stat"><b><%= s.i("total_orders") %></b><span>Total orders</span></div>
    <div class="stat"><b><%= s.i("delivered") %></b><span>Delivered orders</span></div>
    <div class="stat"><b><%= s.i("cancelled") %></b><span>Cancelled orders</span></div>
    <div class="stat"><b><%= s.money("revenue") %></b><span>Revenue (delivered)</span></div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
