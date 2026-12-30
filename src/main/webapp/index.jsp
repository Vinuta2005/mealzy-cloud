<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.mealzy.dao.Row" %>
<%@ page import="com.mealzy.model.FoodCategory" %>
<%@ page import="com.mealzy.util.HtmlUtil" %>
<%
    // If the page was opened directly, load restaurants through /home first
    if (request.getAttribute("restaurants") == null) {
        request.getRequestDispatcher("/home").forward(request, response);
        return;
    }

    @SuppressWarnings("unchecked")
    List<Row> restaurants = (List<Row>) request.getAttribute("restaurants");

    @SuppressWarnings("unchecked")
    List<FoodCategory> foodCategories =
            (List<FoodCategory>) request.getAttribute("foodCategories");

    String searchText = (String) request.getAttribute("q");
    int selectedCategory = (Integer) request.getAttribute("selectedCategory");

    String loggedInName = (String) session.getAttribute("userName");
    Integer loggedInRole = (Integer) session.getAttribute("roleId");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Mealzy | Food Delivery</title>


<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    font-family: 'Poppins', sans-serif;
    background: #fffaf5;
    color: #292929;
}

header {
    background: white;
    padding: 18px 7%;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.logo {
    font-size: 29px;
    font-weight: 800;
    color: #f15a24;
}

nav {
    display: flex;
    align-items: center;
    gap: 25px;
}

nav a {
    text-decoration: none;
    color: #333;
    font-size: 14px;
    font-weight: 500;
}

nav a:hover {
    color: #f15a24;
}

.hero {
    margin: 35px 7%;
    padding: 65px 55px;
    border-radius: 24px;
    background: linear-gradient(120deg, #fff0df, #ffe0c2);
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 30px;
}

.hero-content {
    max-width: 560px;
}

.hero h1 {
    font-size: 43px;
    line-height: 1.3;
    margin-bottom: 18px;
}

.hero h1 span {
    color: #f15a24;
}

.hero p {
    color: #666;
    font-size: 15px;
    line-height: 1.8;
    margin-bottom: 25px;
}

.primary-btn {
    display: inline-block;
    background: #f15a24;
    color: white;
    padding: 13px 27px;
    border-radius: 9px;
    text-decoration: none;
    font-weight: 600;
}

.primary-btn:hover {
    background: #d94a18;
}

.hero-emoji {
    font-size: 145px;
}

.section {
    padding: 25px 7%;
}

.section h2 {
    font-size: 25px;
    margin-bottom: 22px;
}

.categories {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 18px;
}

.category {
    background: white;
    padding: 25px 15px;
    border-radius: 15px;
    text-align: center;
    box-shadow: 0 4px 15px rgba(0,0,0,0.04);
}

.category .emoji {
    font-size: 42px;
    margin-bottom: 10px;
}

.category h3 {
    font-size: 15px;
}

.restaurants {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 22px;
}

.restaurant {
    background: white;
    border-radius: 16px;
    overflow: hidden;
    box-shadow: 0 4px 18px rgba(0,0,0,0.07);
}

.food-image {
    height: 150px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 75px;
    background: #fff0df;
}

.restaurant-info {
    padding: 17px;
}

.restaurant-info h3 {
    margin-bottom: 7px;
    font-size: 17px;
}

.restaurant-info p {
    color: #777;
    font-size: 13px;
}

.rating {
    color: #168b47;
    font-weight: 600;
    margin-top: 10px;
}

/* Restaurant Partner Section */

.partner-section {
    margin: 55px 7%;
    padding: 45px;
    border-radius: 22px;
    background: linear-gradient(120deg, #252525, #414141);
    color: white;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 30px;
}

.partner-content {
    max-width: 620px;
}

.partner-section h2 {
    font-size: 29px;
    margin-bottom: 13px;
}

.partner-section p {
    color: #e0e0e0;
    font-size: 14px;
    line-height: 1.8;
    margin-bottom: 23px;
}

.partner-btn {
    display: inline-block;
    background: #f15a24;
    color: white;
    padding: 13px 25px;
    border-radius: 9px;
    text-decoration: none;
    font-size: 14px;
    font-weight: 600;
}

.partner-btn:hover {
    background: #d94a18;
}

.partner-emoji {
    font-size: 105px;
}

footer {
    margin-top: 45px;
    background: #252525;
    color: white;
    text-align: center;
    padding: 25px;
    font-size: 13px;
}

a.category { text-decoration: none; color: inherit; display: block; }
a.category:hover { box-shadow: 0 6px 20px rgba(241,90,36,0.2); }
a.category.active { outline: 2px solid #f15a24; }
a.restaurant { text-decoration: none; color: inherit; display: block; }
a.restaurant:hover { box-shadow: 0 6px 24px rgba(241,90,36,0.22); }
.search-box { display: flex; gap: 10px; margin-bottom: 22px; flex-wrap: wrap; }
.search-box input[type=text] { flex: 1; min-width: 220px; padding: 13px; border: 1px solid #ddd; border-radius: 9px; font-size: 14px; font-family: inherit; }

@media(max-width: 750px) {

    header {
        flex-direction: column;
        gap: 15px;
    }

    nav {
        flex-wrap: wrap;
        justify-content: center;
    }

    .hero {
        flex-direction: column;
        padding: 35px 25px;
        text-align: center;
    }

    .hero h1 {
        font-size: 32px;
    }

    .hero-emoji {
        font-size: 90px;
    }

    .categories {
        grid-template-columns: repeat(2, 1fr);
    }

    .restaurants {
        grid-template-columns: 1fr;
    }

    .partner-section {
        flex-direction: column;
        text-align: center;
        padding: 30px 22px;
    }

    .partner-section h2 {
        font-size: 24px;
    }

    .partner-emoji {
        font-size: 75px;
    }
}
.partner-section .partner-emblem {width:clamp(144px,18vw,210px);height:auto;aspect-ratio:1;overflow:hidden;border-radius:24%;flex:none;margin:16px}
.partner-section .partner-emblem img {display:block;width:100%;height:100%;object-fit:cover;transform:scale(1.15)}
</style>
<link rel="stylesheet" href="<%=request.getContextPath()%>/assets/mealzy.css?v=13">
<script defer src="<%=request.getContextPath()%>/assets/app.js?v=12" data-token="<%=com.mealzy.util.Csrf.token(session)%>"></script>
<link rel="stylesheet" href="assets/kitchen.css?v=3">
<script defer src="assets/kitchen.js?v=3"></script>
<style>
.categories.photo-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,190px),1fr));gap:18px}
.photo-grid a.category{display:block;padding:0;overflow:hidden;border-radius:18px;background:white;box-shadow:0 4px 16px #4625000d}
.photo-grid .category img{display:block;width:100%;aspect-ratio:1.55;object-fit:cover}
.photo-grid .category h3{margin:0;padding:13px 6px;font-size:16px;text-align:center}
.photo-grid .category:is(.active,:hover){outline:2px solid #ef5a24}
@media(max-width:600px){.categories.photo-grid{grid-template-columns:repeat(2,minmax(0,1fr));gap:12px}}
</style></head>

<body>

<header>

    <a class="logo" href="home">Mealzy</a>

    <nav><a href="#about">About</a>
        <a href="index.jsp">Home</a>
        <a href="#categories">Categories</a>
        <a href="#restaurants">Restaurants</a>
        <% if (loggedInName == null) { %>
            <a href="login.jsp">Login</a>
            <a href="register.jsp">Sign Up</a>
        <% } else { %>
            <% if (Integer.valueOf(1).equals(loggedInRole)) { %>
                <a href="customer/orders">My Orders</a>
                <a href="customer/cart">Cart</a>
                <a href="customer/profile">Profile</a>
            <% } else if (Integer.valueOf(2).equals(loggedInRole)) { %>
                <a href="owner/dashboard">Dashboard</a>
            <% } else if (Integer.valueOf(3).equals(loggedInRole)) { %>
                <a href="delivery/dashboard">Dashboard</a>
            <% } else if (Integer.valueOf(4).equals(loggedInRole)) { %>
                <a href="admin/dashboard">Dashboard</a>
            <% } %>
            <a href="notifications" class="notice-link" title="Notifications"><svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" role="img" aria-label="Notifications"><path d="M5 10a7 7 0 0 1 14 0c0 5 2 5 2 7H3c0-2 2-2 2-7M9 20q3 3 6 0"/></svg></a>
            <span style="font-size:14px;color:#555;">
                Hi, <%= HtmlUtil.escape(loggedInName) %>
            </span>
            <a href="logout">Logout</a>
        <% } %>
    </nav>

</header>

<section class="hero kitchen">
  <video muted loop playsinline preload="metadata" poster="assets/kitchen.jpg" aria-hidden="true" src="assets/kitchen.mp4?v=upload1"></video>
  <div class="hero-content">
    <strong class="eyebrow">MEALZY &nbsp; / &nbsp; FOOD DELIVERY</strong>
    <h1>Your cravings,<br><span>delivered.</span></h1>
    <p>Discover local kitchens, pick your favourites and follow your order to the door.</p>
    <div class="actions"><a href="#restaurants" class="primary-btn">Order Now &nbsp; &#8599;</a>
    <a href="#restaurants" class="explore">Explore Restaurants</a></div>
  </div>
</section>
<section class="section" id="categories">
    <div class="shelf"><h2>What are you craving?</h2><div><button aria-label="Previous dishes" id="prev">&#8592;</button>
    <button aria-label="Next dishes" id="next">&#8594;</button></div></div>
    <div class="dishes">
    <% String[] photos={"selection/egg-biryani","selection/garden-pizza","selection/burger","selection/dosa","selection/curries","selection/stock-indian","selection/chocolate","selection/shakes"};
       String[] labels={"Biryani","Pizza","Burgers","South Indian","North Indian","Indian","Desserts","Beverages"};
       for(int k=0;k<photos.length;k++){
          String term=labels[k].equals("Burgers")?"Burger":labels[k];
          String target="home?q="+java.net.URLEncoder.encode(term,"UTF-8");
          for(FoodCategory cat:foodCategories) if(cat.getCategoryName().toLowerCase().contains(term.toLowerCase())){
              target="home?category="+cat.getFoodCategoryId();break;
          } if(term.equals("Indian")) target="home?category=-1"; %>
        <a href="<%=target%>#restaurants"><img loading="lazy" src="assets/<%=photos[k]%>.jpg" alt=""><%=labels[k]%></a>
    <% } %>
    </div>
    <details><summary>Browse all categories</summary>
    <div class="categories photo-grid">
        <a class="category<%= selectedCategory==-1?" active":"" %>" href="home?category=-1#restaurants">
            <img src="assets/selection/dal.jpg" alt="" loading="lazy"><h3>Indian</h3>
        </a>

        <% for (FoodCategory fc : foodCategories) { %>
            <a class="category<%= selectedCategory == fc.getFoodCategoryId() ? " active" : "" %>"
               href="home?category=<%= fc.getFoodCategoryId() %>#restaurants">
                <% String photo=java.util.Map.of("pizza","selection/cheese","north indian","menu/Butter_chicken","south indian","selection/idli","starters","menu/Spring_roll","breads","menu/Naan","desserts","selection/sundae","beverages","selection/drinks","asian","menu/Pad_thai","burgers","selection/grill","burger","selection/grill").getOrDefault(fc.getCategoryName().trim().toLowerCase(java.util.Locale.ROOT),"selection/veg-biryani"); %>
                <img loading="lazy" src="assets/<%=photo%>.jpg" alt="">
                <h3><%= HtmlUtil.escape(fc.getCategoryName()) %></h3>
            </a>
        <% } %>

    </div>

</details></section>

<section class="section" id="restaurants">

    <h2><%=selectedCategory==-1?"Indian restaurants":searchText.isEmpty()?"Popular Restaurants":"Search results"%></h2>

    <form action="home#restaurants" method="get" class="search-box">
        <input type="text" name="q" value="<%= HtmlUtil.escape(searchText) %>"
               placeholder="Search restaurants, dishes or city">
        <% if (selectedCategory != 0) { %>
            <input type="hidden" name="category" value="<%= selectedCategory %>">
        <% } %>
        <button type="submit" class="primary-btn" style="border:none;cursor:pointer;">Search</button>
        <% if (selectedCategory != 0 || !searchText.isEmpty()) { %>
            <a href="home#restaurants" style="align-self:center;color:#f15a24;">Clear</a>
        <% } %>
    </form>

    <div class="restaurants">

        <% if (restaurants.isEmpty()) { %>

            <p style="color:#777;">
                No restaurants found. Please check back soon!
            </p>

        <% } else {
            java.util.Map<Integer,String> covers = new java.util.HashMap<>();
             {
                for (Row photo : com.mealzy.dao.DaoUtil.query(
                    "SELECT restaurant_id,image_url FROM food_items WHERE image_url LIKE '/assets/%' AND is_available=1 ORDER BY food_item_id")) {
                    covers.putIfAbsent(photo.i("restaurant_id"), photo.esc("image_url"));
                }
            }

            for (Row r : restaurants) {
                boolean open = r.b("is_open");
                int reviewCount = r.i("review_count"); %>

            <a class="restaurant" href="restaurant?id=<%= r.i("restaurant_id") %>">

                <img loading="lazy" class="cover" src="<%= covers.getOrDefault(r.i("restaurant_id"), "assets/selection/stock-partner.jpg") %>" alt="Illustrative menu photograph">

                <div class="restaurant-info">
                    <h3><%= r.esc("restaurant_name") %></h3>
                    <p><%= r.s("cuisines").isEmpty() ? r.esc("city") : r.esc("cuisines") %></p>
                    <p><%= r.s("description").isEmpty() ? "Delicious food awaits!" : r.esc("description") %></p>
                    <b class="menu-link">View Menu &#8599;</b><div class="rating">
                        <% if (reviewCount > 0) { %>&#9733; <%= String.format("%.1f", r.d("avg_rating")) %> (<%= reviewCount %>)<% } else { %>New<% } %>
                        &nbsp;<span style="color:<%= open ? "#168b47" : "#c62828" %>;">&#9679; <%= open ? "Open now" : "Closed" %></span>
                    </div>
                </div>

            </a>

        <%  }
           } %>

    </div>

</section>

<!-- Restaurant Partner Section -->

<section class="partner-section" id="partner">

    <div class="partner-content">

        <h2>Partner with Mealzy!</h2>

        <p>
            Own a restaurant? Join Mealzy and reach more customers.
            Showcase your food, receive online orders and grow
            your restaurant business with us.
        </p>

        <a href="restaurant-register.jsp" class="partner-btn">
            Register Your Restaurant →
        </a>
        <a href="delivery-register" class="partner-btn" style="background:#fff;color:#f15a24;margin-left:10px;">
            Become a Delivery Partner 🛵
        </a>

    </div>

    <div class="partner-visual partner-emblem">
        <img src="assets/mealzy-rider.jpg" alt="Mealzy delivery rider logo" loading="lazy">
    </div>

</section>

<footer id="about"><strong>Mealzy</strong><p>Local restaurants, online ordering and delivery in one place.</p>
 <a href="<%=request.getContextPath()%>/home">Home</a> &nbsp; <a href="<%=request.getContextPath()%>/home#restaurants">Restaurants</a> &nbsp;
 <a href="<%=request.getContextPath()%>/assets/credits.html">Photo and model credits</a><p>&copy; 2026 Mealzy</p></footer>

</body>
</html>
