<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "My Addresses";
    List<Row> addresses = (List<Row>) request.getAttribute("addresses");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>My Addresses</h1>
<p class="sub">Saved delivery addresses.</p>

<div class="grid2">
<div>
    <% if (addresses.isEmpty()) { %><div class="card"><p>No saved addresses yet. Add one using the form.</p></div><% } %>
    <% for (Row a : addresses) { %>
        <div class="card" style="margin-bottom:14px;">
            <h3><%= a.esc("address_type") %> <% if (a.b("is_default")) { %><span class="badge b-green">Default</span><% } %></h3>
            <p><%= a.esc("house_no") %> <%= a.esc("street") %><br>
               <% if (!a.s("landmark").isEmpty()) { %>Near <%= a.esc("landmark") %><br><% } %>
               <%= a.esc("city") %>, <%= a.esc("state") %> &ndash; <%= a.esc("pincode") %></p>
            <div data-pin="address" data-id="<%=a.i("address_id")%>"></div>
            <div class="row" style="margin-top:10px;">
                <% if (!a.b("is_default")) { %>
                <form action="<%= ctx %>/customer/addresses/default" method="post">
                    <input type="hidden" name="addressId" value="<%= a.i("address_id") %>">
                    <button class="btn sm line" type="submit">Make default</button>
                </form>
                <% } %>
                <form action="<%= ctx %>/customer/addresses/delete" method="post" onsubmit="return confirm('Delete this address?');">
                    <input type="hidden" name="addressId" value="<%= a.i("address_id") %>">
                    <button class="btn sm red" type="submit">Delete</button>
                </form>
            </div>
        </div>
    <% } %>
</div>

<div class="card">
    <h2>Add new address</h2>
    <form action="<%= ctx %>/customer/addresses/add" method="post">
        <label for="addressType">Type</label>
        <select id="addressType" name="addressType"><option>Home</option><option>Work</option><option>Other</option></select>
        <label for="houseNo">House / flat no.</label><input id="houseNo" type="text" name="houseNo" maxlength="100">
        <label for="street">Street / area *</label><input id="street" type="text" name="street" required maxlength="150">
        <label for="landmark">Landmark</label><input id="landmark" type="text" name="landmark" maxlength="150">
        <label for="city">City *</label><input id="city" type="text" name="city" required maxlength="100">
        <label for="state">State *</label><input id="state" type="text" name="state" required maxlength="100">
        <label for="pincode">Pincode *</label><input id="pincode" type="text" name="pincode" required maxlength="10">
        <label style="font-weight:400;"><input type="checkbox" name="isDefault" value="1"> Make this my default address</label>
        <br><button class="btn" type="submit">Save address</button>
    </form>
</div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
