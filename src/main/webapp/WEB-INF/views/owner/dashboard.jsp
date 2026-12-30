<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="com.mealzy.model.Restaurant,com.mealzy.dao.Row,com.mealzy.util.HtmlUtil" %>
<%
    Restaurant restaurant = (Restaurant) request.getAttribute("restaurant");
    Row stats = (Row) request.getAttribute("stats");
    String ownerName = (String) session.getAttribute("userName");
    String ctx = request.getContextPath();
    String approval = restaurant.getApprovalStatus();
    String flashMsg = (String) request.getAttribute("flash");
    String flashType = (String) request.getAttribute("flashType");
    int pending = stats.i("pending");
%>
<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Mealzy | Restaurant Dashboard</title>

<link rel="stylesheet" href="<%=request.getContextPath()%>/assets/mealzy.css?v=13">
<script defer src="<%=request.getContextPath()%>/assets/app.js?v=12" data-token="<%=com.mealzy.util.Csrf.token(session)%>"></script>
</head>

<body class="owner partner">

<header class="top"><a class="logo" href="<%=request.getContextPath()%>/home">Mealzy</a>
<nav><a href="<%=request.getContextPath()%>/owner/dashboard" aria-current="page">Dashboard</a>
<a href="<%=request.getContextPath()%>/owner/orders">Orders</a>
<a href="<%=request.getContextPath()%>/manage-menu">Menu</a>
<a href="<%=request.getContextPath()%>/owner/restaurant">Edit Details</a>
<a href="<%=request.getContextPath()%>/owner/reports">Reports</a>
<a href="<%=request.getContextPath()%>/logout">Logout</a></nav></header>

<div class="container">

    <% if (flashMsg != null) { %>
        <div class="flashx <%= "ok".equals(flashType) ? "ok" : "err" %>"><%= HtmlUtil.escape(flashMsg) %></div>
    <% } %>


    <section class="welcome">
        <small>RESTAURANT DASHBOARD</small>
        <h1><%= HtmlUtil.escape(restaurant.getRestaurantName()) %></h1>
        <p>Welcome back, <%= HtmlUtil.escape(ownerName) %></p>
    </section>
    <% if ("APPROVED".equals(approval)) { %>
        <div class="service">
            <div><strong><%= restaurant.isOpen() ? "Open for orders" : "Closed for orders" %></strong>
            <small>Approved restaurant</small></div>
            <form action="<%= ctx %>/owner/restaurant/toggle" method="post">
                <input type="hidden" name="open" value="<%= restaurant.isOpen() ? "0" : "1" %>">
                <button type="submit"><%= restaurant.isOpen() ? "Close restaurant" : "Open restaurant" %></button>
            </form>
        </div>
    <% } else if ("PENDING".equals(approval)) { %>
        <div class="status">
            <strong>Restaurant Status: Pending Approval</strong>
            <p>Your restaurant is waiting for admin approval. Customers cannot see it until it is approved.
               You can already prepare your menu.</p>
        </div>
    <% } else { %>
        <div class="status bad">
            <strong>Restaurant Status: <%= HtmlUtil.statusLabel(approval) %></strong>
            <p>Your restaurant is not visible to customers. Please contact Mealzy support.</p>
        </div>
    <% } %>

    <div class="stats">
        <div class="stat"><b><%= pending %></b><small>New orders waiting</small></div>
        <div class="stat"><b><%= stats.i("today") %></b><small>Orders today</small></div>
        <div class="stat"><b><%= stats.i("delivered") %></b><small>Delivered orders</small></div>
        <div class="stat"><b><%= stats.money("revenue") %></b><small>Revenue (delivered)</small></div>
    </div>


    <h2>Manage restaurant</h2>
    <div class="tools">
        <a href="<%= ctx %>/owner/orders">
            <svg aria-hidden="true" viewBox="0 0 24 24"><path d="M5 3h14v18l-4-2-3 2-3-2-4 2z M9 8h6M9 12h4"/></svg>
            <div><strong>Orders</strong><% if (pending > 0) { %><small><%= pending %> new</small><% } %><p>Prepare orders and assign delivery partners.</p></div>
        </a>
        <a href="<%= ctx %>/manage-menu">
            <svg aria-hidden="true" viewBox="0 0 24 24"><path d="M3 4q5-2 9 1 4-3 9-1v15q-5-2-9 1-4-3-9-1z M12 5v15"/></svg>
            <div><strong>Manage menu</strong><p>Add dishes, change prices and update availability.</p></div>
        </a>
        <a href="<%= ctx %>/owner/reports">
            <svg aria-hidden="true" viewBox="0 0 24 24"><path d="M3 3v18h18 M8 16v-5M13 16V6M18 16V9"/></svg>
            <div><strong>Reports &amp; reviews</strong><p>Track sales and read customer feedback.</p></div>
        </a>
        <a href="<%= ctx %>/my-restaurant">
            <svg aria-hidden="true" viewBox="0 0 24 24"><path d="M3 10l2-7h14l2 7q-3 4-6 0-3 4-6 0-3 4-6 0 M5 13v8h14v-8 M10 21v-6h4v6"/></svg>
            <div><strong>My restaurant</strong><p>View your address, cuisine and contact information.</p></div>
        </a>
        <a href="<%= ctx %>/owner/restaurant">
            <svg aria-hidden="true" viewBox="0 0 24 24"><path d="M4 16L17 3l4 4L8 20l-5 1z M14 6l4 4"/></svg>
            <div><strong>Edit details</strong><p>Update your restaurant profile and location.</p></div>
        </a>
    </div>
</div>
<%@ include file="/WEB-INF/jspf/csrf.jspf" %>
</body>
</html>
