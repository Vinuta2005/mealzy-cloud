<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<%
    String pageTitle = "Delivery Dashboard";
    Row partner = (Row) request.getAttribute("partner");
    Row active = (Row) request.getAttribute("active");
    List<Row> waiting = (List<Row>) request.getAttribute("waiting");
    int completed = (Integer) request.getAttribute("completed");
    String availability = partner.s("availability_status");
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="rider-board">
<h1>Hello, <%= partner.esc("full_name") %></h1>
<p class="sub"><%= partner.esc("vehicle_type") %> &bull; <%= partner.esc("vehicle_number") %> &bull; City: <%= partner.esc("current_city") %></p>

<div class="ride-links">
    <a href="#assignment"><span>Your status</span><strong><%= HtmlUtil.statusLabel(availability) %></strong>
        <small><%= active != null ? "View current order" : "View delivery queue" %> &rarr;</small></a>
    <a href="<%= ctx %>/delivery/history"><span>Completed deliveries</span><strong><%= completed %></strong><small>View history &rarr;</small></a>
    <% if (!"BUSY".equals(availability)) { %>
        <form action="<%= ctx %>/delivery/availability" method="post">
            <input type="hidden" name="status" value="<%= "AVAILABLE".equals(availability) ? "off" : "on" %>">
            <button type="submit" class="shift-action"><span>Availability</span>
                <strong><%= "AVAILABLE".equals(availability) ? "Go offline" : "Go online" %></strong>
                <small><%= "AVAILABLE".equals(availability) ? "Pause new requests" : "Receive new requests" %></small></button>
        </form>
    <% } else if(active != null) { %>
        <a href="#stops"><span>Current delivery</span><strong>Order #<%= active.i("order_id") %></strong><small>Pickup and drop-off &rarr;</small></a>
    <% } %>
</div>
<div id="assignment" tabindex="-1">
<% if (active != null) {
    String ds = active.s("delivery_status");
    String nextLabel = "ASSIGNED".equals(ds) ? "Mark as picked up" : "PICKED_UP".equals(ds) ? "Start delivery (out for delivery)" : "Mark as delivered"; %>
<div class="card current-job">
    <h2>Current delivery &ndash; Order #<%= active.i("order_id") %></h2>
    <% if ("OUT_FOR_DELIVERY".equals(ds)) { %><div data-ride="partner" data-id="<%=active.i("order_id")%>"></div><% } %>
    <span class="badge <%= HtmlUtil.badge(ds) %>"><%= HtmlUtil.statusLabel(ds) %></span>
    <div class="delivery-stops" id="stops" tabindex="-1">
        <div>
            <h3>01 &nbsp; Pickup</h3>
            <p><b><%= active.esc("restaurant_name") %></b><br><%= active.esc("restaurant_address") %>, <%= active.esc("restaurant_city") %><br><a class="call-number" href="tel:<%= active.esc("restaurant_phone") %>"><%= active.esc("restaurant_phone") %></a></p>
        </div>
        <div>
            <h3>02 &nbsp; Drop-off</h3>
            <p><b><%= active.esc("customer_name") %></b> (<a class="call-number" href="tel:<%= active.esc("customer_phone") %>"><%= active.esc("customer_phone") %></a>)<br><%= active.esc("address_text") %></p>
            <% if (!active.s("special_instructions").isEmpty()) { %><p class="muted">Note: <%= active.esc("special_instructions") %></p><% } %>
        </div>
    </div>
    <% if ("COD".equals(active.s("payment_method"))) { %>
        <p class="notice" style="margin-top:12px;">Cash on Delivery &ndash; collect <b><%= active.money("total_amount") %></b> from the customer.</p>
    <% } else { %>
        <p class="muted" style="margin-top:12px;">Already paid online (simulated). Do not collect cash.</p>
    <% } %>
    <form action="<%= ctx %>/delivery/advance" method="post" style="margin-top:12px;">
        <input type="hidden" name="deliveryId" value="<%= active.i("delivery_id") %>">
        <button class="btn" type="submit"><%= nextLabel %></button>
    </form>
</div>
<% } else { %>
    <h2>Available deliveries in <%= partner.esc("current_city") %></h2>
    <% if (!"AVAILABLE".equals(availability)) { %>
        <div class="notice">You are offline. Go online to see and accept deliveries.</div>
    <% } else if (waiting.isEmpty()) { %>
        <div class="card"><p class="muted">No deliveries are waiting right now. This page checks again when you refresh.</p><br><a class="btn line" href="<%= ctx %>/delivery/dashboard">Refresh</a></div>
    <% } %>
    <% for (Row w : waiting) { %>
        <div class="card">
            <h3>Order #<%= w.i("order_id") %> &ndash; <%= w.esc("restaurant_name") %></h3>
            <p class="muted">Pick up: <%= w.esc("restaurant_address") %>, <%= w.esc("restaurant_city") %></p>
            <p class="muted">Deliver to: <%= w.esc("address_text") %></p>
            <p>Order value: <b><%= w.money("total_amount") %></b> &bull; <%= "COD".equals(w.s("payment_method")) ? "Collect cash" : "Prepaid" %></p>
            <form action="<%= ctx %>/delivery/claim" method="post" style="margin-top:10px;">
                <input type="hidden" name="deliveryId" value="<%= w.i("delivery_id") %>">
                <button class="btn green" type="submit">Accept this delivery</button>
            </form>
        </div>
    <% } %>
<% } %>

</div></section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
