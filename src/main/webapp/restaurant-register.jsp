<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Mealzy | Register Your Restaurant</title>

<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: Arial, sans-serif;
}

body {
    min-height: 100vh;
    background: linear-gradient(135deg, #fff3e8, #ffe0cc);
    padding: 35px 15px;
}

.container {
    max-width: 750px;
    margin: auto;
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
}

.subtitle {
    text-align: center;
    color: #777;
    margin: 8px 0 25px;
}

h2 {
    text-align: center;
    color: #292929;
    margin-bottom: 25px;
}

.section-title {
    color: #f45b25;
    font-size: 19px;
    margin: 25px 0 15px;
    padding-bottom: 8px;
    border-bottom: 2px solid #ffe0cc;
}

.form-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 17px;
}

.form-group {
    margin-bottom: 5px;
}

.full-width {
    grid-column: 1 / -1;
}

label {
    display: block;
    margin-bottom: 7px;
    font-weight: bold;
    color: #444;
    font-size: 14px;
}

input, textarea {
    width: 100%;
    padding: 13px;
    border: 1px solid #ddd;
    border-radius: 9px;
    font-size: 15px;
    outline: none;
}

textarea {
    resize: vertical;
    min-height: 90px;
}

input:focus, textarea:focus {
    border-color: #f45b25;
}

button {
    width: 100%;
    padding: 15px;
    border: none;
    border-radius: 9px;
    background: #f45b25;
    color: white;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;
    margin-top: 25px;
}

button:hover {
    background: #d94716;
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

.back-link {
    display: block;
    text-align: center;
    margin-top: 15px;
    color: #777;
    text-decoration: none;
    font-size: 14px;
}

@media(max-width: 600px) {
    .container {
        padding: 22px;
    }

    .form-grid {
        grid-template-columns: 1fr;
    }

    .full-width {
        grid-column: auto;
    }
}
</style>
<link rel="stylesheet" href="<%=request.getContextPath()%>/assets/mealzy.css?v=13">
<script defer src="<%=request.getContextPath()%>/assets/app.js?v=12" data-token="<%=com.mealzy.util.Csrf.token(session)%>"></script>
</head>

<body class="auth">

<div class="container">

    <a class="logo" href="home">Mealzy</a>

    <p class="subtitle">
        Grow your restaurant business with Mealzy!
    </p>

    <h2>Register Your Restaurant</h2>

    <% if(request.getParameter("error")!=null){ %>
      <p class="message error" role="alert"><%= "password".equals(request.getParameter("error")) ?
        "Passwords must match." : "Registration failed. Check the owner email and phone are unique, both phone numbers are valid and all required fields are filled." %></p>
    <% } %>
    <form action="restaurant-register" method="post">

        <h3 class="section-title">Owner Details</h3>

        <div class="form-grid">

            <div class="form-group">
                <label>Owner Full Name</label>
                <input type="text" name="fullName"
                       placeholder="Enter your full name" required>
            </div>

            <div class="form-group">
                <label>Owner Phone Number</label>
                <input type="tel" name="ownerPhone"
                       placeholder="Enter phone number"
                       maxlength="13" pattern="([+]91)?[1-9][0-9]{9}" title="Enter a 10-digit Indian number" required>
            </div>

            <div class="form-group full-width">
                <label>Owner email · use this to log in</label>
                <input type="email" name="ownerEmail" autocomplete="username"
                       placeholder="Enter your email address" required>
            </div>

            <div class="form-group">
                <label>Password</label>
                <input type="password" autocomplete="new-password" name="password"
                       placeholder="Create a password (min 8 characters)" minlength="8" required>
            </div>

            <div class="form-group">
                <label>Confirm Password</label>
                <input type="password" autocomplete="new-password" name="confirmPassword"
                       placeholder="Confirm your password" required>
            </div>

        </div>

        <h3 class="section-title">Restaurant Details</h3>

        <div class="form-grid">

            <div class="form-group full-width">
                <label>Restaurant Name</label>
                <input type="text" name="restaurantName"
                       placeholder="Enter restaurant name" required>
            </div>

            <div class="form-group">
                <label>Restaurant Phone</label>
                <input type="tel" name="restaurantPhone"
                       placeholder="Enter restaurant phone"
                       maxlength="13" pattern="([+]91)?[1-9][0-9]{9}" title="Enter a 10-digit Indian number" required>
            </div>

            <div class="form-group">
                <label>Restaurant contact email · separate from login</label>
                <input type="email" name="restaurantEmail" autocomplete="off"
                       placeholder="Enter restaurant email">
            </div>

            <div class="form-group full-width">
                <label>Restaurant Description</label>
                <textarea name="description"
                          placeholder="Tell customers about your restaurant"></textarea>
            </div>

            <div class="form-group full-width">
                <label>Restaurant Address</label>
                <input type="text" name="address"
                       placeholder="Enter complete address" required>
            </div>

            <div class="form-group">
                <label>City</label>
                <input type="text" name="city"
                       placeholder="Enter city" required>
            </div>

            <div class="form-group">
                <label>State</label>
                <input type="text" name="state"
                       placeholder="Enter state" required>
            </div>

            <div class="form-group">
                <label>Pincode</label>
                <input type="text" name="pincode"
                       placeholder="Enter pincode"
                       maxlength="10" required>
            </div>

        </div>

        <button type="submit">
            Register Restaurant
        </button>

    </form>

    <p class="login-link">
        Already have an account?
        <a href="owner/login">Login</a>
    </p>

    <a href="index.jsp" class="back-link">
        ← Back to Mealzy Home
    </a>

</div>

</body>
</html>
