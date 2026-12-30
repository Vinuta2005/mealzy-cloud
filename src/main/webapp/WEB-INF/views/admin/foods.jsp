<%@ page contentType="text/html; charset=UTF-8" import="java.util.List,com.mealzy.dao.Row" %>
<% String pageTitle="Food items"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h1>Food items</h1><p class="sub">Control which dishes appear on each menu. Existing orders are preserved.</p>
<div class="grid">
<% for(Row f:(List<Row>)request.getAttribute("foods")){ %>
<section class="card"><small><%=f.esc("restaurant_name")%></small>
<h2><%=f.esc("item_name")%></h2><p><%=f.money("price")%> · <%=f.b("is_available")?"Available":"Hidden"%></p>
<form method="post" action="<%=ctx%>/admin/foods">
<input type="hidden" name="id" value="<%=f.i("food_item_id")%>">
<button class="btn sm" name="available" value="<%=f.b("is_available")?0:1%>"><%=f.b("is_available")?"Hide item":"Make available"%></button>
</form></section><% } %></div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>