<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" import="com.mealzy.util.HtmlUtil" %>
<%
    Integer code = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
    String message = (String) request.getAttribute("jakarta.servlet.error.message");
    int status = code == null ? 500 : code;
    String pageTitle = status == 404 ? "Page not found" : status == 403 ? "Access denied" : "Something went wrong";
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="card" style="max-width:560px;margin:30px auto;text-align:center;">
    <div style="font-size:60px;">&#127869;</div>
    <h1><%= HtmlUtil.escape(pageTitle) %></h1>
    <p class="sub"><%= status == 404 ? "We could not find what you were looking for." : status == 403 ? "You are not allowed to open this page." : "Please try again in a moment." %></p>
    <% if (message != null && !message.isEmpty() && status < 500) { %><p class="muted"><%= HtmlUtil.escape(message) %></p><br><% } %>
    <a class="btn" href="<%= ctx %>/index.jsp">Go to home page</a>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
