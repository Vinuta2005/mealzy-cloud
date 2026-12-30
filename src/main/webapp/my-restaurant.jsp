<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="com.mealzy.model.Restaurant" %>
<%@ page import="com.mealzy.util.HtmlUtil" %>

<%
    if (session.getAttribute("userId") == null
            || !Integer.valueOf(2).equals(session.getAttribute("roleId"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    Restaurant restaurant =
            (Restaurant) request.getAttribute("restaurant");

    if (restaurant == null) {
        response.sendRedirect("restaurant-dashboard.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Mealzy | My Restaurant</title>

<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: Arial, sans-serif;
}

body {
    background: #f5f6fa;
    color: #333;
}

header {
    background: #ff6b35;
    color: white;
    padding: 20px 6%;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.logo {
    font-size: 26px;
    font-weight: bold;
}

.back {
    background: white;
    color: #ff6b35;
    padding: 10px 18px;
    text-decoration: none;
    border-radius: 6px;
    font-weight: bold;
}

.container {
    max-width: 900px;
    margin: 40px auto;
    padding: 0 20px;
}

.heading {
    margin-bottom: 25px;
}

.heading h1 {
    margin-bottom: 8px;
}

.heading p {
    color: #777;
}

.restaurant-card {
    background: white;
    padding: 30px;
    border-radius: 12px;
    box-shadow: 0 3px 15px rgba(0,0,0,0.06);
}

.restaurant-name {
    color: #ff6b35;
    font-size: 27px;
    margin-bottom: 12px;
}

.status {
    display: inline-block;
    background: #fff3cd;
    color: #856404;
    padding: 8px 14px;
    border-radius: 20px;
    margin-bottom: 25px;
    font-size: 14px;
    font-weight: bold;
}

.details {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 22px;
}

.detail {
    border-bottom: 1px solid #eee;
    padding-bottom: 14px;
}

.detail label {
    display: block;
    color: #888;
    font-size: 13px;
    margin-bottom: 7px;
}

.detail p {
    font-size: 16px;
    font-weight: 500;
    overflow-wrap: anywhere;
}

.description {
    margin-top: 25px;
}

.description h3 {
    margin-bottom: 10px;
    color: #ff6b35;
}

.description p {
    line-height: 1.6;
    color: #666;
}

@media(max-width: 600px) {
    .details {
        grid-template-columns: 1fr;
    }

    .restaurant-card {
        padding: 20px;
    }
}
</style>
<link rel="stylesheet" href="<%=request.getContextPath()%>/assets/mealzy.css?v=13">
<script defer src="<%=request.getContextPath()%>/assets/app.js?v=12" data-token="<%=com.mealzy.util.Csrf.token(session)%>"></script>
</head>

<body class="owner">

<header class="top"><a class="logo" href="<%=request.getContextPath()%>/home">Mealzy</a>
<nav><a href="<%=request.getContextPath()%>/owner/dashboard">Dashboard</a>
<a href="<%=request.getContextPath()%>/owner/orders">Orders</a>
<a href="<%=request.getContextPath()%>/manage-menu">Menu</a>
<a href="<%=request.getContextPath()%>/owner/restaurant">Edit Details</a>
<a href="<%=request.getContextPath()%>/owner/reports">Reports</a>
<a href="<%=request.getContextPath()%>/logout">Logout</a></nav></header>

<div class="container">

    <div class="heading">
        <h1>My Restaurant 🏪</h1>
        <p>View your registered restaurant information.</p>
    </div>

    <div class="restaurant-card">

        <h2 class="restaurant-name">
            <%= HtmlUtil.escape(restaurant.getRestaurantName()) %>
        </h2>

        <div class="status">
            Approval Status:
            <%= HtmlUtil.escape(restaurant.getApprovalStatus()) %>
        </div>

        <div class="details">

            <div class="detail">
                <label>Restaurant ID</label>
                <p><%= restaurant.getRestaurantId() %></p>
            </div>

            <div class="detail">
                <label>Owner User ID</label>
                <p><%= restaurant.getOwnerUserId() %></p>
            </div>

            <div class="detail">
                <label>Restaurant Phone</label>
                <p><%= HtmlUtil.escape(restaurant.getPhone()) %></p>
            </div>

            <div class="detail">
                <label>Restaurant Email</label>
                <p><%= HtmlUtil.escape(restaurant.getEmail() == null
                        ? "Not provided" : restaurant.getEmail()) %></p>
            </div>

            <div class="detail">
                <label>City</label>
                <p><%= HtmlUtil.escape(restaurant.getCity()) %></p>
            </div>

            <div class="detail">
                <label>State</label>
                <p><%= HtmlUtil.escape(restaurant.getState()) %></p>
            </div>

            <div class="detail">
                <label>Pincode</label>
                <p><%= HtmlUtil.escape(restaurant.getPincode()) %></p>
            </div>

            <div class="detail">
                <label>Restaurant Availability</label>
                <p><%= restaurant.isOpen() ? "Open" : "Closed" %></p>
            </div>

        </div>

        <div class="description">
            <h3>Restaurant Address</h3>
            <p><%= HtmlUtil.escape(restaurant.getAddress()) %></p>
        </div>

        <div class="description">
            <h3>About Restaurant</h3>
            <p><%= HtmlUtil.escape(restaurant.getDescription() == null
                    ? "No description available."
                    : restaurant.getDescription()) %></p>
        </div>

    </div>

</div>

</body>
</html>
