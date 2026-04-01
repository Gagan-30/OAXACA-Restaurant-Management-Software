-- Cleanup with Cascade to ensure all dependencies are removed
DROP TABLE IF EXISTS payment CASCADE;
DROP TABLE IF EXISTS order_item CASCADE;
DROP TABLE IF EXISTS menu_item CASCADE;
DROP TABLE IF EXISTS restaurant_table CASCADE;
DROP TABLE IF EXISTS notification CASCADE;
DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- 1. Users table (Waiters, Chefs, Managers)
CREATE TABLE users (
  id SERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  username VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(30) DEFAULT 'WAITER', -- 'WAITER', 'KITCHEN', 'MANAGER', 'ADMIN'
  sales_count INT NOT NULL DEFAULT 0,
  total_revenue DOUBLE PRECISION NOT NULL DEFAULT 0.00
);

-- 2. Restaurant Tables
CREATE TABLE restaurant_table (
  id SERIAL PRIMARY KEY,
  table_number INT NOT NULL UNIQUE,
  assigned_waiter_id INT,
  is_table_occupied BOOLEAN NOT NULL DEFAULT FALSE,
  payment_requested BOOLEAN NOT NULL DEFAULT FALSE,
  current_guests INT NOT NULL DEFAULT 0,
  capacity INT NOT NULL,
  section VARCHAR(100), -- 'Balcony', 'Main Floor', 'Garden'
  
  -- Fixed reference to users table
  FOREIGN KEY (assigned_waiter_id) REFERENCES users (id) ON DELETE SET NULL
);

-- 3. Menu Items
CREATE TABLE menu_item (
  id SERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  category VARCHAR(50) NOT NULL, -- 'Starter', 'Main', 'Dessert', 'Drink'
  description TEXT,
  ingredients TEXT,
  unit_cost_price DOUBLE PRECISION NOT NULL, -- Cost to produce 1 unit
  selling_price DOUBLE PRECISION NOT NULL,   -- Customer price
  available BOOLEAN NOT NULL DEFAULT TRUE,
  quantity_in_stock INT DEFAULT 0,
  calories INT,
  allergies TEXT,
  vegetarian BOOLEAN NOT NULL DEFAULT FALSE,
  halal BOOLEAN NOT NULL DEFAULT FALSE,
  gluten_free BOOLEAN NOT NULL DEFAULT FALSE,
  image_url VARCHAR(500)
);

-- 4. Orders
CREATE TABLE orders (
  id SERIAL PRIMARY KEY,
  table_id INT NOT NULL,
  user_id INT NOT NULL, -- The waiter who took the order
  order_status VARCHAR(50) NOT NULL DEFAULT 'PENDING', -- 'PENDING', 'PREPARING', 'READY', 'DELIVERED'
  bill_status VARCHAR(20) DEFAULT 'OPEN', -- 'OPEN', 'PAID', 'CANCELLED'
  total_price DOUBLE PRECISION NOT NULL DEFAULT 0.00,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  confirmed_by_kitchen_at TIMESTAMP,
  
  FOREIGN KEY (table_id) REFERENCES restaurant_table (id),
  FOREIGN KEY (user_id) REFERENCES users (id)
);

-- 5. Order Items (The specific dishes in an order)
CREATE TABLE order_item (
  id SERIAL PRIMARY KEY,
  order_id INT NOT NULL,
  menu_item_id INT NOT NULL,
  quantity INT NOT NULL CHECK (quantity > 0),
  special_instructions VARCHAR(300),
  item_status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- 'PENDING', 'COOKING', 'READY', 'SERVED'
  
  -- Snapshot price to maintain accurate history
  price_at_order_time DOUBLE PRECISION NOT NULL, 

  FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
  FOREIGN KEY (menu_item_id) REFERENCES menu_item (id)
);

-- 6. Payments
CREATE TABLE payment (
  id SERIAL PRIMARY KEY,
  order_id INT NOT NULL UNIQUE,
  amount DOUBLE PRECISION NOT NULL,
  method VARCHAR(30) NOT NULL, -- 'CASH', 'CARD', 'STRIPE'
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  transaction_id VARCHAR(100), -- For Stripe/Processor tracking
  payment_intent_id VARCHAR(100), 
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  processed_at TIMESTAMP,
  
  FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
);

-- 7. Notifications
CREATE TABLE notification (
  id SERIAL PRIMARY KEY,
  user_id INT NOT NULL, -- Targeted user/waiter
  type VARCHAR(50) NOT NULL, -- 'ORDER_READY', 'SERVICE_REQUEST', 'BILL_REQUEST'
  message VARCHAR(500) NOT NULL,
  is_read BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  
  FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- Performance Indexes
CREATE INDEX idx_orders_table ON orders(table_id);
CREATE INDEX idx_orders_status ON orders(order_status);
CREATE INDEX idx_order_items_order ON order_item(order_id);
CREATE INDEX idx_menu_item_category ON menu_item(category);
CREATE INDEX idx_notification_unread ON notification(user_id) WHERE is_read = FALSE;