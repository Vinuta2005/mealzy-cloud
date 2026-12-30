<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Manage Users";
    List<Row> users = (List<Row>) request.getAttribute("users");
    String[] roleNames = {"No role", "Customer", "Restaurant owner", "Delivery partner", "Admin"};
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Users</h1>
<p class="sub">Block or unblock accounts. A blocked user cannot log in. Admin accounts are protected.</p>

<label for="filterRole">Show accounts</label>
<select id="filterRole" onchange="document.querySelectorAll('[data-role]').forEach(row=>row.hidden=!!this.value &amp;&amp; row.dataset.role!==this.value)">
<option value="">All roles</option><option value="1">Customers</option><option value="2">Owners</option><option value="3">Delivery partners</option><option value="4">Admins</option></select>
<div class="tablewrap"><table>
    <tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>Role</th><th>Joined</th><th>Status</th><th></th></tr>
    <% for (Row u : users) { int role = u.i("role_id"); String st = u.s("account_status"); %>
    <tr data-role="<%= role %>">
        <td><%= u.i("user_id") %></td><td><%= u.esc("full_name") %></td><td><%= u.esc("email") %></td><td><%= u.esc("phone") %></td>
        <td><%= role >= 0 && role <= 4 ? roleNames[role] : "Unknown" %></td><td><%= u.dt("created_at") %></td>
        <td><span class="badge <%= HtmlUtil.badge(st) %>"><%= HtmlUtil.statusLabel(st) %></span></td>
        <td>
            <% if (role != 4) { %>
            <form action="<%= ctx %>/admin/user/status" method="post">
                <input type="hidden" name="userId" value="<%= u.i("user_id") %>">
                <input type="hidden" name="newStatus" value="<%= "BLOCKED".equals(st) ? "ACTIVE" : "BLOCKED" %>">
                <button class="btn sm <%= "BLOCKED".equals(st) ? "green" : "red" %>" type="submit"><%= "BLOCKED".equals(st) ? "Unblock" : "Block" %></button>
            </form>
            <% } %>
        </td>
    </tr>
    <% } %>
</table></div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
