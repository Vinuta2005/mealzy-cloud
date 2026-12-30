<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%
    // The dashboard is now loaded by a servlet so it can show real data.
    response.sendRedirect(request.getContextPath() + "/owner/dashboard");
%>
