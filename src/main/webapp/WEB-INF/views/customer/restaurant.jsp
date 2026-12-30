<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.util.HtmlUtil" %>
<%
    Row restaurant = (Row) request.getAttribute("restaurant");
    List<Row> items = (List<Row>) request.getAttribute("items");
    List<Row> reviews = (List<Row>) request.getAttribute("reviews");
    String pageTitle = restaurant.s("restaurant_name");
    boolean isOpen = restaurant.b("is_open");
    int ratingCount = restaurant.i("review_count");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<% boolean canOrder = hdrR == 1 && isOpen; %>

<div class="card">
    <h1><%= restaurant.esc("restaurant_name") %></h1>
    <p class="muted"><%= restaurant.esc("cuisines") %></p>
    <p style="margin:8px 0;"><%= restaurant.esc("description") %></p>
    <p class="muted">&#128205; <%= restaurant.esc("address") %>, <%= restaurant.esc("city") %> &nbsp;|&nbsp; &#9742; <%= restaurant.esc("phone") %></p>
    <p style="margin-top:8px;">
        <span class="badge <%= isOpen ? "b-green" : "b-red" %>"><%= isOpen ? "Open now" : "Closed" %></span>
        <% if (ratingCount > 0) { %>
            <span class="stars"><%= HtmlUtil.stars((int) Math.round(restaurant.d("avg_rating").doubleValue())) %></span>
            <%= String.format("%.1f", restaurant.d("avg_rating")) %> (<%= ratingCount %> reviews)
        <% } else { %>
            <span class="muted">No reviews yet</span>
        <% } %>
    </p>
    <% if (!isOpen) { %><p class="notice" style="margin-top:12px;">This restaurant is closed right now. You can browse the menu but cannot order.</p><% } %>
</div>

<h2>Menu</h2>

<% if (items.isEmpty()) { %>
    <p class="muted">This restaurant has not added any available food items yet.</p>
<% } %>

<%
    String lastCategory = null;
    for (Row item : items) {
        String category = item.s("category_name");
        if (!category.equals(lastCategory)) {
            if (lastCategory != null) { %></div><% } %>
            <h3 style="margin:22px 0 12px;"><%= HtmlUtil.emoji(category) %> <%= HtmlUtil.escape(category) %></h3>
            <div class="grid">
<%          lastCategory = category;
        }
%>
    <div class="item">
        <% if (!item.s("image_url").isEmpty()) { %>
            <img src="<%= java.util.Map.of("/mealzyqa/assets/biryani.jpg",ctx+"/assets/selection/chicken-biryani.jpg","/mealzyqa/assets/desserts.jpg",ctx+"/assets/selection/"+(item.i("food_item_id")%3==0?"jamun":item.i("food_item_id")%3==1?"festival":"syrup")+".jpg","/mealzyqa/assets/burger.jpg",ctx+"/assets/selection/burger.jpg","/mealzyqa/assets/south-indian.jpg",ctx+"/assets/selection/dosa.jpg","/mealzyqa/assets/menu/Idli.jpg",ctx+"/assets/selection/idli.jpg","/mealzyqa/assets/menu/Dal_makhani.jpg",ctx+"/assets/selection/dal.jpg").getOrDefault(item.s("image_url"),item.esc("image_url")) %>" alt="<%= item.esc("item_name") %>">
        <% } else { %>
            <div class="ph" data-food="<%=item.esc("item_name")%>"></div>
        <% } %>
        <div class="body">
            <h3><a href="<%= ctx %>/food-item?id=<%= item.i("food_item_id") %>" style="color:inherit;text-decoration:none;"><%= item.esc("item_name") %></a></h3>
            <p class="muted"><%= item.esc("description") %></p>
            <p class="price"><%= item.money("price") %></p>
            <% if (canOrder) { %>
                <form action="<%= ctx %>/customer/cart/add" method="post" class="row">
                    <input type="hidden" name="foodItemId" value="<%= item.i("food_item_id") %>">
                    <input type="hidden" name="restaurantId" value="<%= restaurant.i("restaurant_id") %>">
                    <input type="hidden" name="quantity" value="1">
                    <span data-step="<%=item.i("food_item_id")%>"></span>
                    <button class="btn sm" type="submit">Add to cart</button>
                </form>
            <% } else if (hdrR == 0 && isOpen) { %>
                <a class="btn sm line" href="<%= ctx %>/login.jsp">Login to order</a>
            <% } %>
        </div>
    </div>
<% } %>
<% if (lastCategory != null) { %></div><% } %>

<h2 style="margin-top:34px;">Customer reviews</h2>
<% if (reviews.isEmpty()) { %>
    <p class="muted">No reviews yet. Order and be the first to review!</p>
<% } %>
<% for (Row rv : reviews) { %>
    <div class="card" style="padding:14px 18px;margin-bottom:12px;">
        <span class="stars"><%= HtmlUtil.stars(rv.i("rating")) %></span>
        <b><%= rv.esc("full_name") %></b> <span class="muted"><%= rv.dt("created_at") %></span>
        <p><%= rv.esc("review_comment") %></p>
    </div>
<% } %>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
