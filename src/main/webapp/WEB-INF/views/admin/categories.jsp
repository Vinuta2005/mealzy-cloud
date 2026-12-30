<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Categories";
    List<FoodCategory> foodCategories = (List<FoodCategory>) request.getAttribute("foodCategories");
    List<RestaurantCategory> cuisines = (List<RestaurantCategory>) request.getAttribute("cuisines");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Categories</h1>
<p class="sub">Food categories (used for menu items and the home page) and restaurant cuisine types.</p>

<div class="grid2">
<div>
    <h2>Food categories</h2>
    <div class="tablewrap"><table>
        <tr><th>Name &amp; description</th><th></th></tr>
        <% for (FoodCategory c : foodCategories) { %>
        <tr><td>
            <form action="<%= ctx %>/admin/category/update" method="post" class="row">
                <input type="hidden" name="id" value="<%= c.getFoodCategoryId() %>">
                <input type="text" name="name" value="<%= HtmlUtil.escape(c.getCategoryName()) %>" required maxlength="100" style="width:150px;">
                <input type="text" name="description" value="<%= HtmlUtil.escape(c.getDescription()) %>" style="width:200px;" placeholder="Description">
                <button class="btn sm line" type="submit">Save</button>
            </form></td>
            <td><form action="<%= ctx %>/admin/category/delete" method="post" onsubmit="return confirm('Delete this category?');">
                <input type="hidden" name="id" value="<%= c.getFoodCategoryId() %>"><button class="btn sm red" type="submit">Delete</button></form></td></tr>
        <% } %>
    </table></div>
</div>
<div class="card">
    <h2>Add food category</h2>
    <form action="<%= ctx %>/admin/category/add" method="post">
        <label for="name">Name</label><input id="name" type="text" name="name" required maxlength="100">
        <label for="description">Description</label><input id="description" type="text" name="description">
        <br><button class="btn" type="submit">Add category</button>
    </form>
</div>
</div>

<div class="grid2">
<div>
    <h2>Restaurant cuisine types</h2>
    <div class="tablewrap"><table>
        <tr><th>Cuisine</th><th></th></tr>
        <% for (RestaurantCategory c : cuisines) { %>
        <tr><td><%= HtmlUtil.escape(c.getCategoryName()) %></td>
            <td><form action="<%= ctx %>/admin/cuisine/delete" method="post" onsubmit="return confirm('Delete this cuisine type?');">
                <input type="hidden" name="id" value="<%= c.getCategoryId() %>"><button class="btn sm red" type="submit">Delete</button></form></td></tr>
        <% } %>
    </table></div>
</div>
<div class="card">
    <h2>Add cuisine type</h2>
    <form action="<%= ctx %>/admin/cuisine/add" method="post">
        <label for="cname">Name</label><input id="cname" type="text" name="name" required maxlength="100">
        <br><button class="btn" type="submit">Add cuisine</button>
    </form>
</div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
