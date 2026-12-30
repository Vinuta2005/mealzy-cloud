<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.util.HtmlUtil" %>
<%
    Row order = (Row) request.getAttribute("order");
    String pageTitle = "Payment";
%>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="card" style="max-width:520px;margin:0 auto;">
    <h1>Pay for Order #<%= order.i("order_id") %></h1>
    <p class="sub"><%= order.esc("restaurant_name") %></p>

    <div class="simbox">
        <b>&#9888; This is a SIMULATED payment page.</b><br>
        No real payment gateway is connected and no money is charged. Card details are not sent anywhere.
        Choose the button below to simulate a successful or a failed payment.
    </div>

    <p class="total" style="margin-bottom:14px;">Amount: <%= order.money("total_amount") %></p>

    <form action="<%= ctx %>/customer/pay" method="post">
        <input type="hidden" name="orderId" value="<%= order.i("order_id") %>">
        <label>Card number (demo only)</label><input type="text" placeholder="4111 1111 1111 1111" autocomplete="off">
        <label>Name on card (demo only)</label><input type="text" placeholder="Your name" autocomplete="off">
        <div class="form-grid">
            <div><label>Expiry</label><input type="text" placeholder="MM/YY" autocomplete="off"></div>
            <div><label>CVV</label><input type="password" placeholder="123" autocomplete="off"></div>
        </div>
        <br>
        <div class="row">
            <button class="btn green" type="submit" name="result" value="success">Pay now (simulate success)</button>
            <button class="btn red" type="submit" name="result" value="fail">Simulate failure</button>
        </div>
    </form>
    <p class="muted" style="margin-top:14px;">If you leave this page, you can pay later from your order page, or cancel the order.</p>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
