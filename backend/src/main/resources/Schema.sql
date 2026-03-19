DROP TABLE IF EXISTS order_item CASCADE;
DROP TABLE IF EXISTS menu_item CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS notification CASCADE;

CREATE TABLE users (
  id SERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  username VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(30) DEFAULT 'WAITER',
  sales_count INT NOT NULL DEFAULT 0
);

CREATE TABLE restaurant_table (
  id SERIAL PRIMARY KEY,
  table_number INT NOT NULL UNIQUE,
  assigned_waiter_id INT,
  is_table_occupied BOOLEAN NOT NULL DEFAULT FALSE,
  payment_requested BOOLEAN NOT NULL DEFAULT FALSE,
  current_guests INT NOT NULL DEFAULT 0,
  capacity INT,
  section VARCHAR(100),

  FOREIGN KEY (assigned_waiter_id) REFERENCES waiter (id)
);

CREATE TABLE menu_item (
  id SERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  ingredients TEXT,
  extra_ingredients TEXT,
  cost_price DOUBLE PRECISION NOT NULL,
  quanitity_per_bulk INT NOT NULL,
  unit_cost_price DOUBLE PRECISION NOT NULL,
  selling_price DOUBLE PRECISION NOT NULL,
  profit_margin DOUBLE PRECISION NOT NULL,
  price DOUBLE PRECISION NOT NULL,
  bulk_cost_price DOUBLE PRECISION NOT NULL DEFAULT 0,
  quantity_per_bulk_purchase INT DEFAULT 0,
  available BOOLEAN NOT NULL DEFAULT TRUE,
  quantity INT,
  calories INT,
  category VARCHAR(50) NOT NULL,
  allergies TEXT,
  vegetarian BOOLEAN NOT NULL DEFAULT FALSE,
  image_url VARCHAR(500)
 );

CREATE INDEX idx_menuitem_profit_margin ON menu_item(profit_margin);
CREATE INDEX idx_menuitem_selling_price ON menu_item(selling_price);
CREATE INDEX idx_menuitem_unit_cost_price ON menu_item(unit_cost_price);

 
CREATE TABLE orders (
  id SERIAL PRIMARY KEY,
  table_number INT NOT NULL,
  order_status VARCHAR(50) NOT NULL,
  user_id INT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  total_price DOUBLE PRECISION NOT NULL DEFAULT 0.00,
  confirmed_by_waiter_at TIMESTAMP,
  confirmed_by_kitchen_at TIMESTAMP,
  bill_status VARCHAR(20) DEFAULT 'OPEN',
  payment_status VARCHAR(20) DEFAULT 'UNPAID',
  
  FOREIGN KEY (user_id) REFERENCES users (id)
);
  
CREATE TABLE order_item(
  id SERIAL PRIMARY KEY,
  order_id INT NOT NULL,
  menu_item_id INT NOT NULL,
  quantity INT NOT NULL CHECK (quantity>0),
  special_instructions VARCHAR(300),
  item_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

  FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
  FOREIGN KEY (menu_item_id) REFERENCES menu_item(id)
);

CREATE TABLE notification (
  id SERIAL PRIMARY KEY,
  user_id INT NOT NULL,
  type VARCHAR(50) NOT NULL,
  message VARCHAR(500) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  read BOOLEAN NOT NULL DEFAULT FALSE,
  
  FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE payment(
  id SERIAL PRIMARY KEY,
  order_id INT NOT NULL UNIQUE,
  amount DOUBLE PRECISION NOT NULL,
  method VARCHAR(30) NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'UNPAID',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  processed_at TIMESTAMP,
  transaction_id VARCHAR(100),
  
  FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
);

CREATE INDEX idx_notification_user_id ON notification(user_id);
CREATE INDEX idx_notification_created_at ON notification(created_at);