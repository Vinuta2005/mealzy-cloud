<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.util.HtmlUtil" %>
<%
    Row item = (Row) request.getAttribute("item");
    String pageTitle = item.s("item_name");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<% boolean canOrder = hdrR == 1 && item.b("is_open") && item.b("is_available"); %>

<div class="card grid2">
    <div>
        <% if (!item.s("image_url").isEmpty()) { %>
            <img src="<%= java.util.Map.of("/mealzyqa/assets/biryani.jpg",ctx+"/assets/selection/chicken-biryani.jpg","/mealzyqa/assets/desserts.jpg",ctx+"/assets/selection/"+(item.i("food_item_id")%3==0?"jamun":item.i("food_item_id")%3==1?"festival":"syrup")+".jpg","/mealzyqa/assets/burger.jpg",ctx+"/assets/selection/burger.jpg","/mealzyqa/assets/south-indian.jpg",ctx+"/assets/selection/dosa.jpg","/mealzyqa/assets/menu/Idli.jpg",ctx+"/assets/selection/idli.jpg","/mealzyqa/assets/menu/Dal_makhani.jpg",ctx+"/assets/selection/dal.jpg").getOrDefault(item.s("image_url"),item.esc("image_url")) %>" alt="<%= item.esc("item_name") %>" style="width:100%;border-radius:14px;max-height:360px;object-fit:cover;">
        <% } else { %>
            <div class="item"><div class="ph" data-food="<%=item.esc("item_name")%>"></div></div>
        <% } %>
    </div>
    <div>
        <h1><%= item.esc("item_name") %></h1>
        <p class="muted"><%= HtmlUtil.escape(item.s("category_name")) %> &bull; from
            <a href="<%= ctx %>/restaurant?id=<%= item.i("restaurant_id") %>"><%= item.esc("restaurant_name") %></a></p>
        <p style="margin:14px 0;"><%= item.s("description").isEmpty() ? "No description provided." : item.esc("description") %></p>
        <p class="price total"><%= item.money("price") %></p>
        <p style="margin:10px 0;">
            <span class="badge <%= item.b("is_available") ? "b-green" : "b-red" %>"><%= item.b("is_available") ? "Available" : "Currently unavailable" %></span>
            <% if (!item.b("is_open")) { %><span class="badge b-red">Restaurant closed</span><% } %>
        </p>
        <% if (canOrder) { %>
            <form action="<%= ctx %>/customer/cart/add" method="post" class="row">
                <input type="hidden" name="foodItemId" value="<%= item.i("food_item_id") %>">
                <input type="hidden" name="restaurantId" value="<%= item.i("restaurant_id") %>">
                <input type="hidden" name="quantity" value="1">
                    <span data-step="<%=item.i("food_item_id")%>"></span>
                <button class="btn" type="submit">Add to cart</button>
            </form>
        <% } else if (hdrR == 0) { %>
            <a class="btn line" href="<%= ctx %>/login.jsp">Login to order</a>
        <% } %>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
