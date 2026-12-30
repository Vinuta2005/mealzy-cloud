CREATE DATABASE mealzy_demo CHARACTER SET utf8mb4;
USE mealzy_demo;
CREATE TABLE `coupons` (
  `coupon_id` int NOT NULL AUTO_INCREMENT,
  `coupon_code` varchar(50) NOT NULL,
  `discount_type` enum('PERCENTAGE','FIXED') NOT NULL,
  `discount_value` decimal(10,2) NOT NULL,
  `minimum_order_amount` decimal(10,2) DEFAULT '0.00',
  `maximum_discount` decimal(10,2) DEFAULT NULL,
  `start_date` date NOT NULL,
  `expiry_date` date NOT NULL,
  `is_active` tinyint(1) DEFAULT '1',
  PRIMARY KEY (`coupon_id`),
  UNIQUE KEY `coupon_code` (`coupon_code`)
);
CREATE TABLE `food_categories` (
  `food_category_id` int NOT NULL AUTO_INCREMENT,
  `category_name` varchar(100) NOT NULL,
  `description` text,
  PRIMARY KEY (`food_category_id`)
);
CREATE TABLE `restaurant_categories` (
  `category_id` int NOT NULL AUTO_INCREMENT,
  `category_name` varchar(100) NOT NULL,
  PRIMARY KEY (`category_id`),
  UNIQUE KEY `category_name` (`category_name`)
);
CREATE TABLE `roles` (
  `role_id` int NOT NULL AUTO_INCREMENT,
  `role_name` varchar(50) NOT NULL,
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `role_name` (`role_name`)
);
CREATE TABLE `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `phone` varchar(16) NOT NULL,
  `password` varchar(255) NOT NULL,
  `account_status` enum('ACTIVE','INACTIVE','BLOCKED') DEFAULT 'ACTIVE',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `phone` (`phone`)
);
CREATE TABLE `delivery_partners` (
  `partner_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `vehicle_type` varchar(50) DEFAULT NULL,
  `vehicle_number` varchar(30) DEFAULT NULL,
  `availability_status` enum('AVAILABLE','BUSY','OFFLINE') DEFAULT 'OFFLINE',
  `current_city` varchar(100) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`partner_id`),
  UNIQUE KEY `user_id` (`user_id`),
  CONSTRAINT `delivery_partners_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
);
CREATE TABLE `notifications` (
  `notification_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `notification_title` varchar(150) NOT NULL,
  `notification_message` text NOT NULL,
  `is_read` tinyint(1) DEFAULT '0',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
);
CREATE TABLE `restaurants` (
  latitude decimal(9,6), longitude decimal(10,6),
  `restaurant_id` int NOT NULL AUTO_INCREMENT,
  `owner_user_id` int NOT NULL,
  `restaurant_name` varchar(150) NOT NULL,
  `description` text,
  `phone` varchar(16) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `address` varchar(255) NOT NULL,
  `city` varchar(100) NOT NULL,
  `state` varchar(100) NOT NULL,
  `pincode` varchar(10) NOT NULL,
  `approval_status` enum('PENDING','APPROVED','REJECTED','SUSPENDED') DEFAULT 'PENDING',
  `is_open` tinyint(1) DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`restaurant_id`),
  KEY `owner_user_id` (`owner_user_id`),
  CONSTRAINT `restaurants_ibfk_1` FOREIGN KEY (`owner_user_id`) REFERENCES `users` (`user_id`)
);
CREATE TABLE `carts` (
  `cart_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `restaurant_id` int NOT NULL,
  `cart_status` enum('ACTIVE','CHECKED_OUT','ABANDONED') DEFAULT 'ACTIVE',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_id`),
  KEY `user_id` (`user_id`),
  KEY `restaurant_id` (`restaurant_id`),
  CONSTRAINT `carts_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `carts_ibfk_2` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`restaurant_id`)
);
CREATE TABLE `food_items` (
  `food_item_id` int NOT NULL AUTO_INCREMENT,
  `restaurant_id` int NOT NULL,
  `food_category_id` int NOT NULL,
  `item_name` varchar(150) NOT NULL,
  `description` text,
  `price` decimal(10,2) NOT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `is_available` tinyint(1) DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`food_item_id`),
  KEY `restaurant_id` (`restaurant_id`),
  KEY `food_category_id` (`food_category_id`),
  CONSTRAINT `food_items_ibfk_1` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`restaurant_id`),
  CONSTRAINT `food_items_ibfk_2` FOREIGN KEY (`food_category_id`) REFERENCES `food_categories` (`food_category_id`)
);
CREATE TABLE `cart_items` (
  `cart_item_id` int NOT NULL AUTO_INCREMENT,
  `cart_id` int NOT NULL,
  `food_item_id` int NOT NULL,
  `quantity` int NOT NULL DEFAULT '1',
  `added_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_item_id`),
  UNIQUE KEY `cart_id` (`cart_id`,`food_item_id`),
  KEY `food_item_id` (`food_item_id`),
  CONSTRAINT `cart_items_ibfk_1` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`cart_id`),
  CONSTRAINT `cart_items_ibfk_2` FOREIGN KEY (`food_item_id`) REFERENCES `food_items` (`food_item_id`)
);
CREATE TABLE `restaurant_category_mapping` (
  `restaurant_id` int NOT NULL,
  `category_id` int NOT NULL,
  PRIMARY KEY (`restaurant_id`,`category_id`),
  KEY `category_id` (`category_id`),
  CONSTRAINT `restaurant_category_mapping_ibfk_1` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`restaurant_id`),
  CONSTRAINT `restaurant_category_mapping_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `restaurant_categories` (`category_id`)
);
CREATE TABLE `user_addresses` (
  latitude decimal(9,6), longitude decimal(10,6),
  `address_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `address_type` varchar(30) DEFAULT NULL,
  `house_no` varchar(100) DEFAULT NULL,
  `street` varchar(150) DEFAULT NULL,
  `landmark` varchar(150) DEFAULT NULL,
  `city` varchar(100) NOT NULL,
  `state` varchar(100) NOT NULL,
  `pincode` varchar(10) NOT NULL,
  `is_default` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`address_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `user_addresses_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
);
CREATE TABLE `orders` (
  `order_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `restaurant_id` int NOT NULL,
  `address_id` int NOT NULL,
  `total_amount` decimal(10,2) NOT NULL,
  `order_status` enum('PENDING','ACCEPTED','PREPARING','READY_FOR_PICKUP','PICKED_UP','OUT_FOR_DELIVERY','DELIVERED','CANCELLED') DEFAULT 'PENDING',
  `special_instructions` text,
  `placed_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  KEY `user_id` (`user_id`),
  KEY `restaurant_id` (`restaurant_id`),
  KEY `address_id` (`address_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`restaurant_id`),
  CONSTRAINT `orders_ibfk_3` FOREIGN KEY (`address_id`) REFERENCES `user_addresses` (`address_id`)
);
CREATE TABLE `cancellations` (
  `cancellation_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `cancelled_by_user_id` int DEFAULT NULL,
  `cancellation_reason` varchar(255) NOT NULL,
  `cancelled_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`cancellation_id`),
  UNIQUE KEY `order_id` (`order_id`),
  KEY `cancelled_by_user_id` (`cancelled_by_user_id`),
  CONSTRAINT `cancellations_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `cancellations_ibfk_2` FOREIGN KEY (`cancelled_by_user_id`) REFERENCES `users` (`user_id`)
);
CREATE TABLE `deliveries` (
  `delivery_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `delivery_status` enum('WAITING','ASSIGNED','PICKED_UP','OUT_FOR_DELIVERY','DELIVERED','FAILED') DEFAULT 'WAITING',
  `pickup_time` timestamp NULL DEFAULT NULL,
  `delivered_time` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`delivery_id`),
  UNIQUE KEY `order_id` (`order_id`),
  CONSTRAINT `deliveries_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`)
);
CREATE TABLE `delivery_assignments` (
  `assignment_id` int NOT NULL AUTO_INCREMENT,
  `delivery_id` int NOT NULL,
  `partner_id` int NOT NULL,
  `assignment_status` enum('PENDING','ACCEPTED','REJECTED','EXPIRED','CANCELLED','COMPLETED') DEFAULT 'PENDING',
  `assigned_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `responded_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`assignment_id`),
  KEY `delivery_id` (`delivery_id`),
  KEY `partner_id` (`partner_id`),
  CONSTRAINT `delivery_assignments_ibfk_1` FOREIGN KEY (`delivery_id`) REFERENCES `deliveries` (`delivery_id`),
  CONSTRAINT `delivery_assignments_ibfk_2` FOREIGN KEY (`partner_id`) REFERENCES `delivery_partners` (`partner_id`)
);
CREATE TABLE `order_coupons` (
  `order_coupon_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `coupon_id` int NOT NULL,
  `discount_amount` decimal(10,2) NOT NULL,
  PRIMARY KEY (`order_coupon_id`),
  UNIQUE KEY `order_id` (`order_id`),
  KEY `coupon_id` (`coupon_id`),
  CONSTRAINT `order_coupons_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `order_coupons_ibfk_2` FOREIGN KEY (`coupon_id`) REFERENCES `coupons` (`coupon_id`)
);
CREATE TABLE `order_items` (
  `order_item_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `food_item_id` int NOT NULL,
  `item_name` varchar(150) NOT NULL,
  `quantity` int NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  PRIMARY KEY (`order_item_id`),
  KEY `order_id` (`order_id`),
  KEY `food_item_id` (`food_item_id`),
  CONSTRAINT `order_items_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `order_items_ibfk_2` FOREIGN KEY (`food_item_id`) REFERENCES `food_items` (`food_item_id`)
);
CREATE TABLE `payments` (
  `payment_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `payment_method` enum('COD','ONLINE') NOT NULL,
  `payment_status` enum('PENDING','SUCCESS','FAILED','REFUNDED') DEFAULT 'PENDING',
  `amount` decimal(10,2) NOT NULL,
  `transaction_id` varchar(150) DEFAULT NULL,
  `paid_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`payment_id`),
  KEY `order_id` (`order_id`),
  CONSTRAINT `payments_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`)
);
CREATE TABLE `refunds` (
  `refund_id` int NOT NULL AUTO_INCREMENT,
  `payment_id` int NOT NULL,
  `refund_amount` decimal(10,2) NOT NULL,
  `refund_reason` varchar(255) DEFAULT NULL,
  `refund_status` enum('PENDING','PROCESSED','FAILED') DEFAULT 'PENDING',
  `refund_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`refund_id`),
  KEY `payment_id` (`payment_id`),
  CONSTRAINT `refunds_ibfk_1` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`payment_id`)
);
CREATE TABLE `reviews` (
  `review_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `user_id` int NOT NULL,
  `restaurant_id` int NOT NULL,
  `rating` int NOT NULL,
  `review_comment` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`review_id`),
  UNIQUE KEY `order_id` (`order_id`),
  KEY `user_id` (`user_id`),
  KEY `restaurant_id` (`restaurant_id`),
  CONSTRAINT `reviews_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `reviews_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `reviews_ibfk_3` FOREIGN KEY (`restaurant_id`) REFERENCES `restaurants` (`restaurant_id`)
);
CREATE TABLE `user_roles` (
  `user_id` int NOT NULL,
  `role_id` int NOT NULL,
  `assigned_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `role_id` (`role_id`),
  CONSTRAINT `user_roles_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `user_roles_ibfk_2` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`)
);
CREATE TABLE menu_photos (filename VARCHAR(40) PRIMARY KEY, photo MEDIUMBLOB NOT NULL);


-- The four roles (the application relies on these exact IDs)
INSERT IGNORE INTO roles (role_id, role_name) VALUES
 (1, 'CUSTOMER'), (2, 'RESTAURANT_OWNER'), (3, 'DELIVERY_PARTNER'), (4, 'ADMIN');

-- Food categories (shown on the home page and used by menu items)
INSERT INTO food_categories (category_name, description)
SELECT 'Pizza', 'Pizzas and Italian bakes' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Pizza');
INSERT INTO food_categories (category_name, description)
SELECT 'Burgers', 'Burgers and sandwiches' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Burgers');
INSERT INTO food_categories (category_name, description)
SELECT 'Biryani', 'Biryani and rice dishes' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Biryani');
INSERT INTO food_categories (category_name, description)
SELECT 'Desserts', 'Sweets and desserts' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Desserts');
INSERT INTO food_categories (category_name, description)
SELECT 'Starters', 'Starters and appetizers' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Starters');
INSERT INTO food_categories (category_name, description)
SELECT 'Chinese', 'Chinese and noodles' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Chinese');
INSERT INTO food_categories (category_name, description)
SELECT 'Main Course', 'Curries and main dishes' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Main Course');
INSERT INTO food_categories (category_name, description)
SELECT 'Beverages', 'Cold and hot drinks' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Beverages');
INSERT INTO food_categories (category_name, description)
SELECT 'Breads', 'Rotis, naan and breads' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Breads');
INSERT INTO food_categories (category_name, description)
SELECT 'Snacks', 'Quick bites and fries' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Snacks');
INSERT INTO food_categories (category_name, description)
SELECT 'Salads', 'Fresh salads and healthy bowls' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'Salads');
INSERT INTO food_categories (category_name, description)
SELECT 'South Indian', 'Dosa, idli and more' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name = 'South Indian');

-- Restaurant cuisine types (owners pick these on their restaurant page)
INSERT IGNORE INTO restaurant_categories (category_name) VALUES
 ('Indian'),
 ('North Indian'),
 ('South Indian'),
 ('Chinese'),
 ('Italian'),
 ('Fast Food'),
 ('Biryani'),
 ('Desserts'),
 ('Beverages'),
 ('Continental');

-- Two sample coupons so you can test discounts (admins can add more)
INSERT IGNORE INTO coupons
 (coupon_code, discount_type, discount_value, minimum_order_amount, maximum_discount, start_date, expiry_date, is_active)
VALUES
 ('SAVE10', 'PERCENTAGE', 10.00, 200.00, 100.00, '2026-01-01', '2027-12-31', 1),
 ('FLAT50', 'FIXED',      50.00, 300.00, NULL,   '2026-01-01', '2027-12-31', 1);

-- Quick check
SELECT * FROM roles;
SELECT food_category_id, category_name FROM food_categories;
INSERT INTO users(full_name,email,phone,password,account_status) VALUES ('Demo kitchen','kitchen1@example.invalid','0000000001','!','BLOCKED'); INSERT INTO restaurants(restaurant_id,owner_user_id,restaurant_name,description,phone,address,city,state,pincode,approval_status,is_open) VALUES (1,LAST_INSERT_ID(),'QA Kitchen',NULL,'0000000000','Demo address','Pune','Maharashtra','411001','APPROVED',1);
INSERT INTO users(full_name,email,phone,password,account_status) VALUES ('Demo kitchen','kitchen3@example.invalid','0000000003','!','BLOCKED'); INSERT INTO restaurants(restaurant_id,owner_user_id,restaurant_name,description,phone,address,city,state,pincode,approval_status,is_open) VALUES (3,LAST_INSERT_ID(),'QA Garden','QA','0000000000','Demo address','Pune','Maharashtra','411001','APPROVED',1);
INSERT INTO users(full_name,email,phone,password,account_status) VALUES ('Demo kitchen','kitchen4@example.invalid','0000000004','!','BLOCKED'); INSERT INTO restaurants(restaurant_id,owner_user_id,restaurant_name,description,phone,address,city,state,pincode,approval_status,is_open) VALUES (4,LAST_INSERT_ID(),'Copper Tandoor','Charcoal grills and creamy Punjabi curries','0000000000','Demo address','Pune','Maharashtra','411001','APPROVED',1);
INSERT INTO users(full_name,email,phone,password,account_status) VALUES ('Demo kitchen','kitchen5@example.invalid','0000000005','!','BLOCKED'); INSERT INTO restaurants(restaurant_id,owner_user_id,restaurant_name,description,phone,address,city,state,pincode,approval_status,is_open) VALUES (5,LAST_INSERT_ID(),'Curry Leaf Tiffins','Fresh breakfast from the steamer and griddle','0000000000','Demo address','Pune','Maharashtra','411001','APPROVED',1);
INSERT INTO users(full_name,email,phone,password,account_status) VALUES ('Demo kitchen','kitchen6@example.invalid','0000000006','!','BLOCKED'); INSERT INTO restaurants(restaurant_id,owner_user_id,restaurant_name,description,phone,address,city,state,pincode,approval_status,is_open) VALUES (6,LAST_INSERT_ID(),'Lime Wok','Wok noodles, seafood rice and crispy rolls','0000000000','Demo address','Pune','Maharashtra','411001','APPROVED',1);
INSERT INTO users(full_name,email,phone,password,account_status) VALUES ('Demo kitchen','kitchen7@example.invalid','0000000007','!','BLOCKED'); INSERT INTO restaurants(restaurant_id,owner_user_id,restaurant_name,description,phone,address,city,state,pincode,approval_status,is_open) VALUES (7,LAST_INSERT_ID(),'Green Thali','Vegetarian curries and freshly made breads','0000000000','Demo address','Pune','Maharashtra','411001','APPROVED',1);
INSERT INTO users(full_name,email,phone,password,account_status) VALUES ('Demo kitchen','kitchen8@example.invalid','0000000008','!','BLOCKED'); INSERT INTO restaurants(restaurant_id,owner_user_id,restaurant_name,description,phone,address,city,state,pincode,approval_status,is_open) VALUES (8,LAST_INSERT_ID(),'Saffron Dum House','Slow-cooked biryani and tandoori specials','0000000000','Demo address','Pune','Maharashtra','411001','APPROVED',1);
INSERT INTO users(full_name,email,phone,password,account_status) VALUES ('Demo kitchen','kitchen9@example.invalid','0000000009','!','BLOCKED'); INSERT INTO restaurants(restaurant_id,owner_user_id,restaurant_name,description,phone,address,city,state,pincode,approval_status,is_open) VALUES (9,LAST_INSERT_ID(),'The Corner Oven','Pizza, burgers and quick bites','0000000000','Demo address','Pune','Maharashtra','411001','APPROVED',1);
INSERT IGNORE INTO restaurant_categories(category_name) VALUES ('North Indian'); INSERT INTO restaurant_category_mapping SELECT 4,category_id FROM restaurant_categories WHERE category_name='North Indian';
INSERT IGNORE INTO restaurant_categories(category_name) VALUES ('South Indian'); INSERT INTO restaurant_category_mapping SELECT 5,category_id FROM restaurant_categories WHERE category_name='South Indian';
INSERT IGNORE INTO restaurant_categories(category_name) VALUES ('Asian'); INSERT INTO restaurant_category_mapping SELECT 6,category_id FROM restaurant_categories WHERE category_name='Asian';
INSERT IGNORE INTO restaurant_categories(category_name) VALUES ('Vegetarian'); INSERT INTO restaurant_category_mapping SELECT 7,category_id FROM restaurant_categories WHERE category_name='Vegetarian';
INSERT IGNORE INTO restaurant_categories(category_name) VALUES ('Biryani'); INSERT INTO restaurant_category_mapping SELECT 8,category_id FROM restaurant_categories WHERE category_name='Biryani';
INSERT IGNORE INTO restaurant_categories(category_name) VALUES ('Cafe'); INSERT INTO restaurant_category_mapping SELECT 9,category_id FROM restaurant_categories WHERE category_name='Cafe';
INSERT INTO food_categories(category_name) SELECT 'Pizza' WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name='Pizza');
INSERT INTO food_categories(category_name) SELECT 'North Indian' WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name='North Indian');
INSERT INTO food_categories(category_name) SELECT 'Starters' WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name='Starters');
INSERT INTO food_categories(category_name) SELECT 'Breads' WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name='Breads');
INSERT INTO food_categories(category_name) SELECT 'Desserts' WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name='Desserts');
INSERT INTO food_categories(category_name) SELECT 'South Indian' WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name='South Indian');
INSERT INTO food_categories(category_name) SELECT 'Beverages' WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name='Beverages');
INSERT INTO food_categories(category_name) SELECT 'Asian' WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name='Asian');
INSERT INTO food_categories(category_name) SELECT 'Biryani' WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name='Biryani');
INSERT INTO food_categories(category_name) SELECT 'Burgers' WHERE NOT EXISTS (SELECT 1 FROM food_categories WHERE category_name='Burgers');
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 1,food_category_id,'Veg Cheese Pizza',NULL,125.00,'/assets/selection/stock-partner.jpg',1 FROM food_categories WHERE category_name='Pizza' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 9,food_category_id,'Margherita Pizza','Tomato, mozzarella and fresh basil.',229.00,'/assets/pizza.jpg',1 FROM food_categories WHERE category_name='Pizza' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 4,food_category_id,'Butter Chicken','Tandoori chicken in a creamy tomato and butter gravy.',279.00,'/assets/menu/Butter_chicken.jpg',1 FROM food_categories WHERE category_name='North Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 4,food_category_id,'Dal Makhani','Slow-cooked black lentils finished with butter.',189.00,'/assets/menu/Dal_makhani.jpg',1 FROM food_categories WHERE category_name='North Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 7,food_category_id,'Palak Paneer','Soft paneer in a ginger and spinach sauce.',239.00,'/assets/menu/Palak_paneer.jpg',1 FROM food_categories WHERE category_name='North Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 7,food_category_id,'Chana Masala','Chickpeas simmered with tomato and warming spices.',169.00,'/assets/menu/Chana_masala.jpg',1 FROM food_categories WHERE category_name='North Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 7,food_category_id,'Aloo Gobi','Potato and cauliflower tossed with turmeric and cumin.',159.00,'/assets/menu/Aloo_gobi.jpg',1 FROM food_categories WHERE category_name='North Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 7,food_category_id,'Dal Makhani','Slow-cooked black lentils finished with butter.',189.00,'/assets/menu/Dal_makhani.jpg',1 FROM food_categories WHERE category_name='North Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 8,food_category_id,'Butter Chicken','Tandoori chicken in a creamy tomato and butter gravy.',279.00,'/assets/menu/Butter_chicken.jpg',1 FROM food_categories WHERE category_name='North Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 4,food_category_id,'Paneer Tikka','Paneer cubes grilled with peppers and spiced yoghurt.',219.00,'/assets/menu/Paneer_tikka.jpg',1 FROM food_categories WHERE category_name='Starters' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 4,food_category_id,'Tandoori Chicken','Yoghurt-marinated chicken roasted in the tandoor.',299.00,'/assets/menu/Tandoori_chicken.jpg',1 FROM food_categories WHERE category_name='Starters' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 6,food_category_id,'Spring Rolls','Crispy rolls filled with shredded vegetables.',129.00,'/assets/menu/Spring_roll.jpg',1 FROM food_categories WHERE category_name='Starters' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 8,food_category_id,'Tandoori Chicken','Yoghurt-marinated chicken roasted in the tandoor.',299.00,'/assets/menu/Tandoori_chicken.jpg',1 FROM food_categories WHERE category_name='Starters' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 8,food_category_id,'Paneer Tikka','Paneer cubes grilled with peppers and spiced yoghurt.',219.00,'/assets/menu/Paneer_tikka.jpg',1 FROM food_categories WHERE category_name='Starters' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 9,food_category_id,'Spring Rolls','Crispy rolls filled with shredded vegetables.',129.00,'/assets/menu/Spring_roll.jpg',1 FROM food_categories WHERE category_name='Starters' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 9,food_category_id,'Paneer Tikka','Paneer cubes grilled with peppers and spiced yoghurt.',219.00,'/assets/menu/Paneer_tikka.jpg',1 FROM food_categories WHERE category_name='Starters' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 4,food_category_id,'Plain Naan','Soft tandoor-baked flatbread.',49.00,'/assets/menu/Naan.jpg',1 FROM food_categories WHERE category_name='Breads' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 7,food_category_id,'Layered Paratha','Flaky whole wheat bread cooked on a griddle.',59.00,'/assets/menu/Paratha.jpg',1 FROM food_categories WHERE category_name='Breads' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 7,food_category_id,'Plain Naan','Soft tandoor-baked flatbread.',49.00,'/assets/menu/Naan.jpg',1 FROM food_categories WHERE category_name='Breads' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 8,food_category_id,'Layered Paratha','Flaky whole wheat bread cooked on a griddle.',59.00,'/assets/menu/Paratha.jpg',1 FROM food_categories WHERE category_name='Breads' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 4,food_category_id,'Gulab Jamun','Soft milk dumplings soaked in fragrant sugar syrup.',79.00,'/assets/selection/stock-partner.jpg',1 FROM food_categories WHERE category_name='Desserts' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 6,food_category_id,'Gulab Jamun','Soft milk dumplings soaked in fragrant sugar syrup.',79.00,'/assets/desserts.jpg',1 FROM food_categories WHERE category_name='Desserts' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 8,food_category_id,'Gulab Jamun','Soft milk dumplings soaked in fragrant sugar syrup.',79.00,'/assets/desserts.jpg',1 FROM food_categories WHERE category_name='Desserts' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 9,food_category_id,'Gulab Jamun','Soft milk dumplings soaked in fragrant sugar syrup.',79.00,'/assets/desserts.jpg',1 FROM food_categories WHERE category_name='Desserts' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 5,food_category_id,'Masala Dosa','Crisp dosa folded around a spiced potato filling.',129.00,'/assets/south-indian.jpg',1 FROM food_categories WHERE category_name='South Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 5,food_category_id,'Idli Sambar','Steamed rice cakes with lentil sambar.',89.00,'/assets/menu/Idli.jpg',1 FROM food_categories WHERE category_name='South Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 5,food_category_id,'Medu Vada','Crisp urad dal fritters with chutney.',99.00,'/assets/menu/Medu_vada.jpg',1 FROM food_categories WHERE category_name='South Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 5,food_category_id,'Mini Uttapam','Small savoury rice pancakes with vegetable toppings.',119.00,'/assets/menu/Uttapam.jpg',1 FROM food_categories WHERE category_name='South Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 5,food_category_id,'Rava Upma','Roasted semolina with mustard seeds and curry leaves.',79.00,'/assets/menu/Upma.jpg',1 FROM food_categories WHERE category_name='South Indian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 5,food_category_id,'Mango Lassi','Chilled mango blended with creamy yoghurt.',99.00,'/assets/beverages.jpg',1 FROM food_categories WHERE category_name='Beverages' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 6,food_category_id,'Mango Lassi','Chilled mango blended with creamy yoghurt.',99.00,'/assets/beverages.jpg',1 FROM food_categories WHERE category_name='Beverages' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 9,food_category_id,'Mango Lassi','Chilled mango blended with creamy yoghurt.',99.00,'/assets/beverages.jpg',1 FROM food_categories WHERE category_name='Beverages' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 4,food_category_id,'MilkShakes','Milkshakes',120.00,'/assets/selection/stock-partner.jpg',1 FROM food_categories WHERE category_name='Beverages' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 6,food_category_id,'Prawn Pad Thai','Rice noodles with prawns, tamarind and peanuts.',279.00,'/assets/menu/Pad_thai.jpg',1 FROM food_categories WHERE category_name='Asian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 6,food_category_id,'Seafood Fried Rice','Wok-fried rice with seafood and vegetables.',259.00,'/assets/menu/Fried_rice.jpg',1 FROM food_categories WHERE category_name='Asian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 6,food_category_id,'Shrimp and Meat Chow Mein','Stir-fried noodles with shrimp, meat and greens.',249.00,'/assets/menu/Chow_mein.jpg',1 FROM food_categories WHERE category_name='Asian' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 8,food_category_id,'Chicken Biryani','Fragrant basmati rice layered with spiced chicken.',269.00,'/assets/biryani.jpg',1 FROM food_categories WHERE category_name='Biryani' LIMIT 1;
INSERT INTO food_items(restaurant_id,food_category_id,item_name,description,price,image_url,is_available) SELECT 9,food_category_id,'Veg Cheese Burger','Vegetable patty with cheese and fresh salad.',149.00,'/assets/burger.jpg',1 FROM food_categories WHERE category_name='Burgers' LIMIT 1;
SELECT (SELECT COUNT(*) FROM restaurants) AS restaurants, (SELECT COUNT(*) FROM food_items) AS dishes;
