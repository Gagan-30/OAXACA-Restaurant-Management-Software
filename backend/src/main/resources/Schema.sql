DROP TABLE IF EXISTS order_item CASCADE;
DROP TABLE IF EXISTS menu_item CASCADE;
DROP TABLE IF EXISTS restaurant_table CASCADE;
DROP TABLE IF EXISTS waiter CASCADE;
DROP TABLE IF EXISTS orders CASCADE;

CREATE TABLE waiter (
  id SERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  username VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(30) DEFAULT 'WAITER'
);

CREATE TABLE restaurant_table (
  id SERIAL PRIMARY KEY,
  table_number INT NOT NULL UNIQUE,
  assigned_waiter_id INT,
  is_table_occupied BOOLEAN NOT NULL DEFAULT FALSE,
  current_guests INT NOT NULL DEFAULT 0,
  capacity INT,
  section VARCHAR(100),

  FOREIGN KEY (assigned_waiter_id) REFERENCES waiter (id)
);

CREATE TABLE menu_item (
  id SERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  description VARCHAR(500),
  price DOUBLE PRECISION NOT NULL,
  available BOOLEAN NOT NULL DEFAULT TRUE,
  quantity INT,
  calories INT,
  category VARCHAR(50) NOT NULL,
  display_order INT,
  ingredients TEXT,
  allergies TEXT,
  vegetarian BOOLEAN NOT NULL DEFAULT FALSE,
  image_url VARCHAR(500)
 );

 
CREATE TABLE orders (
  id SERIAL PRIMARY KEY,
  table_number INT NOT NULL,
  order_status VARCHAR(50) NOT NULL,
  waiter_id INT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  total_price DOUBLE PRECISION NOT NULL DEFAULT 0.00,
  confirmed_by_waiter_at TIMESTAMP,
  confirmed_by_kitchen_at TIMESTAMP,
  
  FOREIGN KEY (waiter_id) REFERENCES waiter (id)
);
  
CREATE TABLE order_item(
  id SERIAL PRIMARY KEY,
  order_id INT NOT NULL,
  menu_item_id INT NOT NULL,
  quantity INT NOT NULL CHECK (quantity>0),
  price_at_order_time DOUBLE PRECISION NOT NULL,
  special_instructions VARCHAR(300),
  item_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

  FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
  FOREIGN KEY (menu_item_id) REFERENCES menu_item(id)
);