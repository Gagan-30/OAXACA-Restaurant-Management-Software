# Team Project

This repository has been created to store your Team Project.

You may edit it as you like, but please do not remove the default topics or the project members list. These need to stay as currently defined in order for your lecturer to be able to find and mark your work.


---

Run Frontend site:
```
npm run dev
```

---

Run Backend:
```
mvn spring-boot:run
```

```
mvn compile test checkstyle:check spotbugs:check verify site
```

---
Access Database using website link:

http://localhost:2800/h2-console

Note: (Intellij database viewer works but not simultaneously run with backend)

JDBC = jdbc:h2:file:./data/team28db;MODE=PostgreSQL

No username or password needed (leave blank)

---

Access Swagger UI for Endpoint checking (run backend first)

http://localhost:2800/swagger-ui/index.html#/

---

SQL commands for clearing table 

```
-- Delete all order items first (child table)
DELETE FROM ORDER_ITEM;

-- Delete all orders
DELETE FROM ORDERS;

-- Delete all menu items
DELETE FROM MENU_ITEM;

-- Reset sequences if using auto-generated IDs
ALTER TABLE MENU_ITEM ALTER COLUMN ID RESTART WITH 1;
ALTER TABLE ORDERS ALTER COLUMN ID RESTART WITH 1;
ALTER TABLE ORDER_ITEM ALTER COLUMN ID RESTART WITH 1;
ALTER TABLE WAITER ALTER COLUMN ID RESTART WITH 1;
```