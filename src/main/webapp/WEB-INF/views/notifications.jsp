<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Notifications";
    List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Notifications</h1>
<p class="sub">Updates about your orders and account.</p>

<% if (notifications.isEmpty()) { %><div class="card"><p class="muted">You have no notifications yet.</p></div><% } %>
<% for (Notification n : notifications) { %>
    <div class="card" style="padding:14px 18px;margin-bottom:12px;<%= n.isRead() ? "" : "border-left:5px solid #f15a24;" %>">
        <b><%= HtmlUtil.escape(n.getNotificationTitle()) %></b>
        <% if (!n.isRead()) { %><span class="badge b-yellow">New</span><% } %>
        <p><%= HtmlUtil.escape(n.getNotificationMessage()) %></p>
        <p class="muted"><%= n.getCreatedAt() == null ? "" : new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a").format(n.getCreatedAt()) %></p>
    </div>
<% } %>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
