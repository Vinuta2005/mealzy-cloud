<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<% String pageTitle = "Create Admin"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="card" style="max-width:520px;margin:0 auto;">
    <h1>Create the first admin</h1>
    <p class="sub">This page works only once. After the first admin exists, it switches itself off.</p>
    <form action="<%= ctx %>/admin-setup" method="post">
        <label for="fullName">Full name</label><input id="fullName" type="text" name="fullName" required maxlength="100">
        <label for="email">Email (used to log in)</label><input id="email" type="email" name="email" required maxlength="100">
        <label for="phone">Phone</label><input id="phone" type="tel" name="phone" required maxlength="13" pattern="([+]91)?[1-9][0-9]{9}" title="Enter a 10-digit Indian number">
        <label for="password">Password (min 8 characters)</label><input id="password" type="password" name="password" required minlength="8" maxlength="72">
        <label for="confirmPassword">Confirm password</label><input id="confirmPassword" type="password" name="confirmPassword" required>
        <br><button class="btn" type="submit">Create admin account</button>
    </form>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
