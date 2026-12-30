<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Manage Restaurants";
    List<Row> restaurants = (List<Row>) request.getAttribute("restaurants");
    String filter = (String) request.getAttribute("filter");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Restaurants</h1>
<p class="sub">Approve, reject or suspend restaurants. Only approved restaurants appear to customers.</p>

<div class="tabs">
    <a class="<%= filter.isEmpty() ? "on" : "" %>" href="<%= ctx %>/admin/restaurants">All</a>
    <a class="<%= "PENDING".equals(filter) ? "on" : "" %>" href="<%= ctx %>/admin/restaurants?status=PENDING">Pending</a>
    <a class="<%= "APPROVED".equals(filter) ? "on" : "" %>" href="<%= ctx %>/admin/restaurants?status=APPROVED">Approved</a>
    <a class="<%= "REJECTED".equals(filter) ? "on" : "" %>" href="<%= ctx %>/admin/restaurants?status=REJECTED">Rejected</a>
    <a class="<%= "SUSPENDED".equals(filter) ? "on" : "" %>" href="<%= ctx %>/admin/restaurants?status=SUSPENDED">Suspended</a>
</div>

<div class="tablewrap"><table>
    <tr><th>ID</th><th>Restaurant</th><th>Owner</th><th>Location</th><th>Status</th><th>Actions</th></tr>
    <% if (restaurants.isEmpty()) { %><tr><td colspan="6" class="muted">No restaurants found.</td></tr><% } %>
    <% for (Row r : restaurants) { String st = r.s("approval_status"); %>
    <tr>
        <td><%= r.i("restaurant_id") %></td>
        <td><b><%= r.esc("restaurant_name") %></b><br><span class="muted"><%= r.esc("phone") %></span></td>
        <td><%= r.esc("owner_name") %><br><span class="muted"><%= r.esc("owner_email") %></span></td>
        <td><%= r.esc("address") %>, <%= r.esc("city") %>, <%= r.esc("state") %> <%= r.esc("pincode") %></td>
        <td><span class="badge <%= HtmlUtil.badge(st) %>"><%= HtmlUtil.statusLabel(st) %></span><br><span class="muted"><%= r.b("is_open") ? "Open" : "Closed" %></span></td>
        <td><div class="row">
            <% String[][] acts = {{"APPROVED","Approve","green"},{"REJECTED","Reject","red"},{"SUSPENDED","Suspend","gray"},{"PENDING","Set pending","line"}};
               for (String[] a : acts) { if (!a[0].equals(st)) { %>
                <form action="<%= ctx %>/admin/restaurant/status" method="post">
                    <input type="hidden" name="restaurantId" value="<%= r.i("restaurant_id") %>">
                    <input type="hidden" name="newStatus" value="<%= a[0] %>">
                    <button class="btn sm <%= a[2] %>" type="submit"><%= a[1] %></button>
                </form>
            <% } } %>
        </div></td>
    </tr>
    <% } %>
</table></div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
