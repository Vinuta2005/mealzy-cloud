<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Edit Restaurant";
    Restaurant r = (Restaurant) request.getAttribute("restaurant");
    List<RestaurantCategory> cuisines = (List<RestaurantCategory>) request.getAttribute("cuisines");
    List<Integer> selectedIds = (List<Integer>) request.getAttribute("selectedIds");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="studio-title"><strong>Edit restaurant</strong><h1><%= HtmlUtil.escape(r.getRestaurantName()) %></h1></div><div data-pin="restaurant" data-id="<%=r.getRestaurantId()%>"></div>
<p class="sub">Approval status: <span class="badge <%= HtmlUtil.badge(r.getApprovalStatus()) %>"><%= HtmlUtil.statusLabel(r.getApprovalStatus()) %></span></p>

<div class="card profile-editor">
<form action="<%= ctx %>/owner/restaurant" method="post">
    <div class="form-grid">
        <div class="full"><label for="restaurantName">Restaurant name</label><input id="restaurantName" type="text" name="restaurantName" value="<%= HtmlUtil.escape(r.getRestaurantName()) %>" required maxlength="150"></div>
        <div class="full"><label for="description">Description</label><textarea id="description" name="description"><%= HtmlUtil.escape(r.getDescription()) %></textarea></div>
        <div><label for="phone">Phone</label><input id="phone" type="tel" name="phone" value="<%= HtmlUtil.escape(r.getPhone()) %>" required maxlength="13" pattern="([+]91)?[1-9][0-9]{9}" title="Enter a 10-digit Indian number"></div>
        <div><label for="email">Email</label><input id="email" type="email" name="email" value="<%= HtmlUtil.escape(r.getEmail()) %>"></div>
        <div class="full"><label for="address">Address</label><input id="address" type="text" name="address" value="<%= HtmlUtil.escape(r.getAddress()) %>" required maxlength="255"></div>
        <div><label for="city">City</label><input id="city" type="text" name="city" value="<%= HtmlUtil.escape(r.getCity()) %>" required></div>
        <div><label for="state">State</label><input id="state" type="text" name="state" value="<%= HtmlUtil.escape(r.getState()) %>" required></div>
        <div><label for="pincode">Pincode</label><input id="pincode" type="text" name="pincode" value="<%= HtmlUtil.escape(r.getPincode()) %>" required maxlength="10"></div>
    </div>

    <label>Cuisine types (shown on your restaurant card)</label>
    <% if (cuisines.isEmpty()) { %><p class="muted">The admin has not created any cuisine types yet.</p><% } %>
    <div class="row cuisines">
        <% for (RestaurantCategory c : cuisines) { %>
            <label style="font-weight:400;margin:4px 12px 4px 0;"><input type="checkbox" name="categoryId" value="<%= c.getCategoryId() %>" <%= selectedIds.contains(c.getCategoryId()) ? "checked" : "" %>><%= HtmlUtil.escape(c.getCategoryName()) %></label>
        <% } %>
    </div>
    <br><button class="btn" type="submit">Save changes</button>
    <a class="btn line" href="<%= ctx %>/owner/dashboard">Back to dashboard</a>
</form>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
