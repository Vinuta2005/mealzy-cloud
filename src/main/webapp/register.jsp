<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Mealzy | Create account</title>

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

.error {
    background: #ffe5e5;
    color: #c62828;
    border: 1px solid #ffcaca;
}

.login-link {
    text-align: center;
    margin-top: 22px;
    color: #666;
    font-size: 14px;
}

.login-link a {
    color: #f45b25;
    font-weight: bold;
    text-decoration: none;
}
</style>
<link rel="stylesheet" href="<%=request.getContextPath()%>/assets/mealzy.css?v=13">
<script defer src="<%=request.getContextPath()%>/assets/app.js?v=12" data-token="<%=com.mealzy.util.Csrf.token(session)%>"></script>
<link rel="stylesheet" href="<%=request.getContextPath()%>/assets/account.css">
</head>

<body class="auth account">

<div class="container">

    <a class="logo" href="home">Mealzy</a>

    

    <h2>Create your account</h2>

    <%
        String error = request.getParameter("error");
    %>

    <% if ("password".equals(error)) { %>
        <div class="message error">
            Passwords do not match. Please try again.
        </div>
    <% } else if ("registration".equals(error)) { %>
        <div class="message error">
            Registration failed. Check your details (phone: 10 Indian digits, password: at least 8 characters). Email or phone may already be registered.
        </div>
    <% } %>

    <form action="register" method="post">

        <div class="form-group">
            <label for="fullName">Full Name</label>
            <input type="text" id="fullName" name="fullName"
                   placeholder="Enter your full name" required>
        </div>

        <div class="form-group">
            <label for="email">Email Address</label>
            <input type="email" id="email" name="email"
                   placeholder="Enter your email" required>
        </div>

        <div class="form-group">
            <label for="phone">Phone Number</label>
            <input type="tel" id="phone" name="phone"
                   placeholder="Enter your phone number"
                   maxlength="13" pattern="([+]91)?[1-9][0-9]{9}" title="Enter a 10-digit Indian number" required>
        </div>

        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password"
                   placeholder="Create a password (min 8 characters)" minlength="8" required>
        </div>

        <div class="form-group">
            <label for="confirmPassword">Confirm Password</label>
            <input type="password" id="confirmPassword" name="confirmPassword"
                   placeholder="Confirm your password" required>
        </div>

        <button type="submit">Create account</button>

    </form>

    <p class="login-link">
        Already have an account?
        <a href="login.jsp">Sign in</a>
    </p>

</div>

</body>
</html>
