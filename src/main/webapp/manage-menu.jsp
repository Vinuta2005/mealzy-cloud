<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="java.util.List" %>
<%@ page import="com.mealzy.model.FoodItem" %>
<%@ page import="com.mealzy.model.FoodCategory" %>
<%@ page import="com.mealzy.model.Restaurant" %>
<%@ page import="com.mealzy.util.HtmlUtil" %>

<%
    if (session.getAttribute("userId") == null
            || !Integer.valueOf(2).equals(session.getAttribute("roleId"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<FoodCategory> categories =
            (List<FoodCategory>) request.getAttribute("foodCategories");

    List<FoodItem> foodItems =
            (List<FoodItem>) request.getAttribute("foodItems");

    Restaurant restaurant =
            (Restaurant) request.getAttribute("restaurant");

    String editId = request.getParameter("editId");
    FoodItem editItem = null;

    if (editId != null && foodItems != null) {
        try {
            int id = Integer.parseInt(editId);

            for (FoodItem item : foodItems) {
                if (item.getFoodItemId() == id) {
                    editItem = item;
                    break;
                }
            }
        } catch (NumberFormatException e) {
            editItem = null;
        }
    }
%>

<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Mealzy | Manage Menu</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: Arial, sans-serif;
}

body {
    background: #f4f7fb;
    color: #263248;
}

header {
    background: #102b50;
    color: white;
    padding: 20px 7%;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

header h2 {
    color: #36c5d9;
}

header a {
    color: white;
    text-decoration: none;
}

.container {
    width: 90%;
    max-width: 1100px;
    margin: 35px auto;
}

h1 {
    margin-bottom: 10px;
}

.subtitle {
    color: #777;
    margin-bottom: 25px;
}

.card {
    background: white;
    padding: 25px;
    border-radius: 12px;
    margin-bottom: 30px;
    box-shadow: 0 4px 15px rgba(0,0,0,0.06);
}

.card h2 {
    margin-bottom: 20px;
    color: #102b50;
}

.form-group {
    margin-bottom: 17px;
}

label {
    display: block;
    margin-bottom: 7px;
    font-weight: bold;
}

input, textarea, select {
    width: 100%;
    padding: 12px;
    border: 1px solid #ddd;
    border-radius: 7px;
    font-size: 15px;
}

textarea {
    resize: vertical;
    min-height: 90px;
}

button {
    background: #12a9bd;
    color: white;
    border: none;
    padding: 12px 18px;
    border-radius: 7px;
    cursor: pointer;
    font-size: 14px;
}

button:hover {
    opacity: 0.85;
}

.food-list {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(230px, 1fr));
    gap: 20px;
}

.food-card {
    border: 1px solid #eee;
    padding: 18px;
    border-radius: 10px;
    background: #fff;
}

.food-card img {
    width: 100%;
    height: 160px;
    object-fit: cover;
    border-radius: 8px;
    margin-bottom: 12px;
}

.food-card h3 {
    margin-bottom: 8px;
}

.price {
    color: #079a78;
    font-weight: bold;
    margin-top: 10px;
}

.status {
    margin-top: 10px;
    margin-bottom: 12px;
    font-size: 14px;
    font-weight: bold;
}

.available-text {
    color: #079a78;
}

.unavailable-text {
    color: #d9534f;
}

.empty {
    color: #777;
    padding: 15px 0;
}

.message {
    padding: 12px;
    margin-bottom: 20px;
    border-radius: 7px;
    background: #e0f7ed;
    color: #087c51;
}

.edit-button {
    width: 100%;
    margin-top: 12px;
    background: #12a9bd;
}

.availability-buttons {
    display: flex;
    gap: 8px;
    margin-top: 12px;
}

.availability-buttons form {
    flex: 1;
}

.availability-buttons button {
    width: 100%;
    padding: 10px 5px;
    font-size: 12px;
}

.available-button {
    background: #079a78;
}

.unavailable-button {
    background: #d9534f;
}

.active-button {
    outline: 3px solid #cbd5e1;
    outline-offset: 2px;
}

.delete-button {
    width: 100%;
    margin-top: 10px;
    background: #c62828;
}

.action-form {
    margin: 0;
}

</style>

<script>
function confirmDelete() {
    return confirm(
        "Are you sure you want to delete this food item? This action cannot be undone."
    );
}
</script>

<link rel="stylesheet" href="<%=request.getContextPath()%>/assets/mealzy.css?v=13">
<script defer src="<%=request.getContextPath()%>/assets/app.js?v=12" data-token="<%=com.mealzy.util.Csrf.token(session)%>"></script>
<script defer src="assets/menu-photo.js"></script>
<style>
.photo-picker{padding:18px;background:#fff8ee;border:1px dashed #d6ac90;border-radius:15px;margin:8px 0 18px}
.photo-picker input{max-width:100%;padding:6px;background:transparent;border:none}
.photo-picker input::file-selector-button,.photo-picker button{border:0;border-radius:10px;background:#33241d;color:white;padding:10px 14px;margin-right:10px;cursor:pointer;font:inherit}
.photo-picker p{margin:6px 0;font-size:14px;color:#64554b}
.photo-picker img{width:240px;max-width:100%;height:150px;object-fit:contain;border-radius:12px}
.photo-picker [hidden]{display:none}
</style>
</head>

<body class="owner menu-editor">

<header class="top"><a class="logo" href="<%=request.getContextPath()%>/home">Mealzy</a>
<nav><a href="<%=request.getContextPath()%>/owner/dashboard">Dashboard</a>
<a href="<%=request.getContextPath()%>/owner/orders">Orders</a>
<a href="<%=request.getContextPath()%>/manage-menu">Menu</a>
<a href="<%=request.getContextPath()%>/owner/restaurant">Edit Details</a>
<a href="<%=request.getContextPath()%>/owner/reports">Reports</a>
<a href="<%=request.getContextPath()%>/logout">Logout</a></nav></header>

<div class="container">

    <div class="studio-title">
        <strong>Manage menu</strong>
        <h1><%= HtmlUtil.escape(restaurant != null ? restaurant.getRestaurantName() : "Your Restaurant") %></h1>
        <a href="#dishes">View menu items</a>
    </div>

    <% if ("1".equals(request.getParameter("success"))) { %>
        <div class="message">Food item added successfully!</div>
    <% } %>

    <% if ("1".equals(request.getParameter("updated"))) { %>
        <div class="message">Food item updated successfully!</div>
    <% } %>

    <% if ("1".equals(request.getParameter("deleted"))) { %>
        <div class="message">Food item deleted successfully!</div>
    <% } %>

    <% if ("1".equals(request.getParameter("availabilityUpdated"))) { %>
        <div class="message">Food availability updated successfully!</div>
    <% } %>

    <% if ("1".equals(request.getParameter("photoError"))) { %>
        <p role="alert">Photo could not be saved. Choose a valid JPEG or PNG up to 5 MB and 24 megapixels, or use a URL.</p>
    <% } %>
    <% if ("1".equals(request.getParameter("error"))) { %>
        <div class="message"
             style="background:#ffe5e5;color:#b00020;">
            Unable to process your request. Please check your details and try again.
        </div>
    <% } %>

    <% if (editItem != null) { %>

    <!-- Edit Food Item Form -->

    <div class="card">

        <h2>Edit dish</h2><p class="editing-name"><%= HtmlUtil.escape(editItem.getItemName()) %></p>

        <form action="edit-food-item" method="post" enctype="multipart/form-data">

            <input type="hidden" name="foodItemId"
                   value="<%= editItem.getFoodItemId() %>">

            <div class="form-group">
                <label>Food Name</label>
                <input type="text" name="itemName"
                       value="<%= HtmlUtil.escape(editItem.getItemName()) %>" required>
            </div>

            <div class="form-group">
                <label>Food Category</label>

                <select name="foodCategoryId" required>

                    <% if (categories != null) {
                        for (FoodCategory category : categories) { %>

                        <option value="<%= category.getFoodCategoryId() %>"
                            <%= category.getFoodCategoryId() == editItem.getFoodCategoryId()
                                ? "selected" : "" %>>
                            <%= HtmlUtil.escape(category.getCategoryName()) %>
                        </option>

                    <% }
                    } %>

                </select>
            </div>

            <div class="form-group">
                <label>Description</label>

                <textarea name="description"><%= HtmlUtil.escape(editItem.getDescription()) %></textarea>
            </div>

            <div class="form-group">
                <label>Price (₹)</label>

                <input type="number" name="price"
                       min="0.01" step="0.01"
                       value="<%= editItem.getPrice() %>" required>
            </div>

            <div class="form-group">
                <%@ include file="/WEB-INF/jspf/menu-photo.jspf" %>
            </div>

            <button type="submit">Save changes</button>

            <a href="manage-menu"
               class="btn secondary">
                Cancel
            </a>

        </form>

    </div>

    <% } %>

    <!-- Add Food Item Form -->

    <div class="card">

        <h2>Add a dish</h2>

        <form action="add-food-item" method="post" enctype="multipart/form-data">

            <div class="form-group">
                <label>Food Name</label>

                <input type="text" name="itemName"
                       placeholder="Example: Chicken Biryani" required>
            </div>

            <div class="form-group">
                <label>Food Category</label>

                <select name="foodCategoryId" required>

                    <option value="">Select Category</option>

                    <% if (categories != null) {
                        for (FoodCategory category : categories) { %>

                        <option value="<%= category.getFoodCategoryId() %>">
                            <%= HtmlUtil.escape(category.getCategoryName()) %>
                        </option>

                    <% }
                    } %>

                </select>
            </div>

            <div class="form-group">
                <label>Description</label>

                <textarea name="description"
                    placeholder="Describe your food item"></textarea>
            </div>

            <div class="form-group">
                <label>Price (₹)</label>

                <input type="number" name="price"
                       min="0.01" step="0.01"
                       placeholder="Example: 180" required>
            </div>

            <div class="form-group">
                <%@ include file="/WEB-INF/jspf/menu-photo.jspf" %>
            </div>

            <button type="submit">Add dish</button>

        </form>

    </div>

    <!-- Food Items List -->

    <div class="card">

        <h2 id="dishes">Menu items</h2>

        <% if (foodItems != null && !foodItems.isEmpty()) { %>

            <div class="food-list">

                <% for (FoodItem item : foodItems) { %>

                    <div class="food-card">

                        <% if (item.getImageUrl() != null
                                && !item.getImageUrl().trim().isEmpty()) { %>

                            <img src="<%= HtmlUtil.escape(item.getImageUrl()) %>"
                                 alt="<%= HtmlUtil.escape(item.getItemName()) %>">

                        <% } %>

                        <h3><%= HtmlUtil.escape(item.getItemName()) %></h3>

                        <p>
                            <%= HtmlUtil.escape(item.getDescription()) %>
                        </p>

                        <p class="price">
                            ₹<%= item.getPrice() %>
                        </p>

                        <form action="update-food-availability" method="post" class="dish-stock">
                            <input type="hidden" name="foodItemId" value="<%= item.getFoodItemId() %>">
                            <button type="submit" name="available" value="true"
                                    aria-pressed="<%= item.isAvailable() %>"
                                    aria-label="Available, <%= HtmlUtil.escape(item.getItemName()) %>">Available</button>
                            <button type="submit" name="available" value="false"
                                    aria-pressed="<%= !item.isAvailable() %>"
                                    aria-label="Unavailable, <%= HtmlUtil.escape(item.getItemName()) %>">Unavailable</button>
                        </form>
                        <div class="dish-actions">
                            <a class="btn" href="manage-menu?editId=<%= item.getFoodItemId() %>"
                               aria-label="Edit <%= HtmlUtil.escape(item.getItemName()) %>">Edit</a>
                            <form action="delete-food-item" method="post" onsubmit="return confirmDelete();">
                                <input type="hidden" name="foodItemId" value="<%= item.getFoodItemId() %>">
                                <button type="submit" class="danger" aria-label="Delete <%= HtmlUtil.escape(item.getItemName()) %>">Delete</button>
                            </form>
                        </div>
                    </div>

                <% } %>

            </div>

        <% } else { %>

            <p class="empty">
                No food items added yet. Add your first food item above!
            </p>

        <% } %>

    </div>

</div>

<%@ include file="/WEB-INF/jspf/csrf.jspf" %>

</body>
</html>
