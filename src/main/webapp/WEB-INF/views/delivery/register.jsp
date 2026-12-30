<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.math.BigDecimal,com.mealzy.dao.Row,com.mealzy.model.*,com.mealzy.util.HtmlUtil" %>
<% String pageTitle = "Delivery Partner Sign Up"; %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="card" style="max-width:640px;margin:0 auto;">
    <h1>Become a delivery partner &#128757;</h1>
    <p class="sub">Deliver food in your city and earn with Mealzy.</p>

    <form action="<%= ctx %>/delivery-register" method="post">
        <div class="form-grid">
            <div class="full"><label for="fullName">Full name</label><input id="fullName" type="text" name="fullName" required maxlength="100"></div>
            <div><label for="email">Email</label><input id="email" type="email" name="email" required maxlength="100"></div>
            <div><label for="phone">Phone</label><input id="phone" type="tel" name="phone" required maxlength="13" pattern="([+]91)?[1-9][0-9]{9}" title="Enter a 10-digit Indian number"></div>
            <div><label for="password">Password (min 8 characters)</label><input id="password" type="password" name="password" required minlength="8" maxlength="72"></div>
            <div><label for="confirmPassword">Confirm password</label><input id="confirmPassword" type="password" name="confirmPassword" required></div>
            <div><label for="vehicleType">Vehicle type</label>
                <select id="vehicleType" name="vehicleType" required><option>Bike</option><option>Scooter</option><option>Bicycle</option><option>Car</option></select></div>
            <div><label for="vehicleNumber">Vehicle number</label><input id="vehicleNumber" type="text" name="vehicleNumber" required maxlength="30" placeholder="e.g. KA01AB1234"></div>
            <div class="full"><label for="city">City you deliver in</label><input id="city" type="text" name="city" required maxlength="100"></div>
        </div>
        <br><button class="btn" type="submit">Register</button>
        <a class="btn line" href="<%= ctx %>/login.jsp">I already have an account</a>
    </form>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
