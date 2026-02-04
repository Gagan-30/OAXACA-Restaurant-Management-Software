DROP TABLE IF EXISTS menu_item CASCADE;
DROP TABLE IF EXISTS waiter CASCADE;

CREATE TABLE waiter (
  id SERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  role VARCHAR(30) DEFAULT 'WAITER'
);

CREATE TABLE menu_item (
  id SERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  description VARCHAR(500),
  price DOUBLE PRECISION NOT NULL,
  available BOOLEAN NOT NULL DEFAULT TRUE,
  quantity INT,                    
  category VARCHAR(20) NOT NULL,    
  display_order INT,
  ingredients TEXT,
  allergies TEXT
 );