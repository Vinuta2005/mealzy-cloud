<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "My Profile";
    Row profile = (Row) request.getAttribute("profile");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>My Profile</h1>
<p class="sub">Member since <%= profile.dt("created_at") %></p>

<div class="grid2">
    <div class="card">
        <h2>Personal details</h2>
        <form action="<%= ctx %>/customer/profile" method="post">
            <label for="fullName">Full name</label>
            <input id="fullName" type="text" name="fullName" value="<%= profile.esc("full_name") %>" required maxlength="100">
            <label>Email (cannot be changed)</label>
            <input type="email" value="<%= profile.esc("email") %>" disabled>
            <label for="phone">Phone number</label>
            <input id="phone" type="tel" name="phone" value="<%= profile.esc("phone") %>" required maxlength="13" pattern="([+]91)?[1-9][0-9]{9}" title="Enter a 10-digit Indian number">
            <br><button class="btn" type="submit">Save changes</button>
        </form>
    </div>

    <div class="card">
        <h2>Change password</h2>
        <form action="<%= ctx %>/customer/profile/password" method="post">
            <label for="oldPassword">Current password</label>
            <input id="oldPassword" type="password" name="oldPassword" required>
            <label for="newPassword">New password (min 8 characters)</label>
            <input id="newPassword" type="password" name="newPassword" required minlength="8" maxlength="72">
            <label for="confirmPassword">Confirm new password</label>
            <input id="confirmPassword" type="password" name="confirmPassword" required>
            <br><button class="btn" type="submit">Change password</button>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
