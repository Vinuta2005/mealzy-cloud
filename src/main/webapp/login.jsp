<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%
 String entry=(String)request.getAttribute("entry");
 if(entry==null)entry="/login";
 String root=request.getContextPath();
 String label="Customer";
 if(entry.equals("/owner/login"))label="Restaurant owner";
 if(entry.equals("/customer/login"))label="Customer";
 if(entry.equals("/delivery/login"))label="Delivery partner";
 if(entry.equals("/admin/login"))label="Administrator";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Mealzy | <%=label%> login</title>

<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: Arial, sans-serif;
}

body {
    min-height: 100vh;
    display: flex;
    justify-content: center;
    align-items: center;
    background: linear-gradient(135deg, #fff3e8, #ffe0cc);
    padding: 25px;
}

.container {
    width: 100%;
    max-width: 440px;
    background: white;
    padding: 35px;
    border-radius: 18px;
    box-shadow: 0 10px 35px rgba(0,0,0,0.12);
}

.logo {
    text-align: center;
    color: #f45b25;
    font-size: 34px;
    font-weight: bold;
    margin-bottom: 8px;
}

.subtitle {
    text-align: center;
    color: #777;
    margin-bottom: 28px;
}

h2 {
    text-align: center;
    color: #292929;
    margin-bottom: 25px;
}

.form-group {
    margin-bottom: 17px;
}

label {
    display: block;
    margin-bottom: 7px;
    font-weight: bold;
    color: #444;
    font-size: 14px;
}

input {
    width: 100%;
    padding: 13px;
    border: 1px solid #ddd;
    border-radius: 9px;
    font-size: 15px;
    outline: none;
}

input:focus {
    border-color: #f45b25;
}

button {
    width: 100%;
    padding: 14px;
    border: none;
    border-radius: 9px;
    background: #f45b25;
    color: white;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;
    margin-top: 8px;
}

button:hover {
    background: #d94716;
}

.message {
    padding: 12px;
    margin-bottom: 18px;
    border-radius: 8px;
    text-align: center;
    font-size: 14px;
}

.success {
    background: #e5f7e9;
    color: #247a38;
    border: 1px solid #bce5c5;
}

.error {
    background: #ffe5e5;
    color: #c62828;
    border: 1px solid #ffcaca;
}

.register-link {
    text-align: center;
    margin-top: 22px;
    color: #666;
    font-size: 14px;
}

.register-link a {
    color: #f45b25;
    font-weight: bold;
    text-decoration: none;
}
</style>
<link rel="stylesheet" href="<%=request.getContextPath()%>/assets/mealzy.css?v=13">
<script defer src="<%=request.getContextPath()%>/assets/app.js?v=12" data-token="<%=com.mealzy.util.Csrf.token(session)%>"></script>
<link rel="stylesheet" href="<%=request.getContextPath()%>/assets/account.css">
</head>

<body class="auth account <%= entry.equals("/owner/login") ? "owner-entry" : "" %>">

<div class="container">

    <a class="logo" href="<%=root%>/home">Mealzy</a>

    

    <h2><%="Customer".equals(label)?"Welcome back":label+" sign in"%></h2>
    <% if("Customer".equals(label)){ %><p class="intro">Sign in to order and track your food.</p><% } %>

    <%
        String success = request.getParameter("success");
        String error = request.getParameter("error");
    %>

    <% if ("registered".equals(success)) { %>
        <div class="message success">
            Registration successful! Please log in.
        </div>
    <% } %>

    <% if ("invalid".equals(error)) { %>
        <div class="message error">
            Check your email and password and try again.
        </div>
    <% } %>

    <% if ("delivery".equals(success)) { %>
        <div class="message success">
            Delivery partner account created! Please log in.
        </div>
    <% } %>

    <% if (entry.equals("/admin/login") && "admin".equals(success)) { %>
        <div class="message success">
            Admin account created! Please log in.
        </div>
    <% } %>

    <% if ("restaurant".equals(success)) { %>
        <div class="message success">
            Restaurant registered! Log in to continue. Your restaurant
            will be visible to customers after approval.
        </div>
    <% } %>

    <% if ("inactive".equals(error)) { %>
        <div class="message error">
            Your account is not active. Please contact support.
        </div>
    <% } %>

    <% if ("role".equals(error)) { %>
        <div class="message error">
            Your account has no role assigned. Please contact support.
        </div>
    <% } %>

    <% if("wrongRole".equals(error)){ %><p class="message error">Use the sign-in page for your account type.</p><% } %>
    <form action="<%=root+entry%>" method="post">

        <div class="form-group">
            <label for="email"><%="Restaurant owner".equals(label)?"Owner email (used for registration)":"Account email"%></label>
            <input type="email"
                   id="email" name="email" autocomplete="username"
                   placeholder="Enter your email"
                   required>
        </div>

        <div class="form-group">
            <label for="password">Password</label>
            <input type="password"
                   id="password" name="password" autocomplete="current-password"
                   placeholder="Enter your password"
                   required>
        </div>

        <button type="submit">Sign in</button>

    </form>

    <% if(!entry.equals("/admin/login")){ %>
    <p class="join">New to Mealzy? <a href="<%=root%>/register.jsp">Create an account</a></p>
    <section class="partners" aria-label="Partner accounts">
      <h3>Partner with Mealzy</h3>
      <div><b>Restaurant owner</b><a href="<%=root%>/owner/login">Sign in</a><a href="<%=root%>/restaurant-register.jsp">Register</a></div>
      <div><b>Delivery partner</b><a href="<%=root%>/delivery/login">Sign in</a><a href="<%=root%>/delivery-register">Register</a></div>
    </section>
    <% if(!"Customer".equals(label)){ %><p class="join"><a href="<%=root%>/customer/login">Customer sign in</a></p><% } %>
    <% } %>
</div></body></html>