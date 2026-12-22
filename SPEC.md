# lagerverwaltung - Spec

## 1. Goal

We build a small warehouse management system. It handles articles, storage locations,
stock and customer orders. It makes pick lists with a good walking route and shows some
numbers about the warehouse (KPIs).

It is a student project to learn and show Java, Spring Boot and SQL. It should stay
small, so that I can explain every line.

## 2. Users

| User | What they want to do |
|---|---|
| Warehouse worker | put stock into a location, get a pick list, pick the items, confirm |
| Shift lead | create articles and orders, look at KPIs, export lists, check the ABC analysis |

There is no login. The request contains the worker's name (`performedBy`), so we can see
in the history who did something. This is not secure. It is only ok for a demo.

## 3. Tech

- Java 21, Spring Boot 3 (web, data-jpa, validation)
- PostgreSQL 16 in Docker Compose
- Maven, JUnit 5
- springdoc-openapi for Swagger UI
- CSV export written by ourselves. Excel (Apache POI) only if there is time.
- Dashboard: one HTML page with plain JavaScript

We use PostgreSQL and not MariaDB because it is more like Oracle. It has sequences and
window functions, and PL/pgSQL looks similar to PL/SQL.

We write the tables ourselves in `schema.sql` and the test data in `data.sql`. Hibernate
only checks that the entities fit the tables.

## 4. Layers

controller -> service -> repository -> database

| Layer | Job | Why it is separate |
|---|---|---|
| controller | reads the request, checks the input, sends the answer | no business rules in the web code |
| service | business rules and transactions | easy to test, and the emulator can use it too |
| repository | database queries | SQL is in one place |

The API uses small DTO records, not the entities. So we can change the database without
changing the API.

## 5. Data model

| Table | Columns | Rules |
|---|---|---|
| article | id, sku, name | sku is unique |
| storage_location | id, zone, aisle, shelf, level | (zone, aisle, shelf, level) is unique |
| stock | id, article_id, location_id, quantity, reserved | (article, location) is unique, 0 ≤ reserved ≤ quantity |
| customer_order | id, customer_name, status, created_at, finished_at | status: NEW, PICKING, DONE |
| order_line | id, order_id, article_id, quantity | quantity > 0, each article only once per order |
| reservation | id, order_line_id, stock_id, quantity | which stock is reserved for which line |
| pick_list | id, order_id, status, created_at, confirmed_at | one per order, status: OPEN, CONFIRMED |
| pick_list_item | id, pick_list_id, stock_id, quantity, position | position is the place in the route |
| stock_movement | id, article_id, location_id, order_id, type, quantity, performed_by, created_at | type: PUT_IN, RESERVE, PICK. We only add rows, we never change them. |

We need the `reservation` table because one order line can be reserved from more than one
location. The pick list has to know which ones.

Available stock = quantity - reserved.

## 6. Warehouse layout

- 100 locations: 10 aisles, 5 shelves per aisle, 2 levels per shelf
- Zone A is aisles 1-3 (front), zone B is aisles 4-6, zone C is aisles 7-10
- Every walk starts and ends at the depot. It is at the front, next to aisle 1.
- There is one cross aisle at the front and one at the back
- Walking distance: 1 per shelf, 3 from one aisle to the next. Levels do not count.

## 7. Features and acceptance criteria

### F1 Setup and test data
- `docker compose up` starts the database and the app.
- The database has 100 locations, 50 articles and some stock.
- A restart does not create the test data twice.

### F2 Articles
- We can create an article and list all articles.
- A sku that already exists gives 409. An empty sku or name gives 400.

### F3 Put stock into a location
- Stock of an article is added to a location (new row or higher quantity).
- Quantity 0 or less gives 400. Unknown article or location gives 404.
- A PUT_IN movement is saved.

### F4 Create an order and reserve stock
- An order has a customer name and at least one line.
- Stock is reserved from the front locations first. It can come from several locations.
- If one line cannot be fully reserved, the whole order is rejected with 409. The message
  shows the sku, the requested amount and the available amount. Nothing is saved.
- Every reservation saves a RESERVE movement.
- Two orders at the same time cannot reserve the same items (row lock in the database).

### F5 Pick list and route
- Each order can get one pick list. A second try gives 409. The order changes to PICKING.
- Items are sorted by zone, then aisle. In the 1st, 3rd, ... visited aisle we go up the
  shelves. In the 2nd, 4th, ... we go down (snake route).
- The answer shows the walking distance in the order of the order lines and in the order
  of the route.
- The snake route is a simple rule. It is not always the shortest way, so we show both
  numbers as they are.

### F6 Confirm picking
- Confirming lowers quantity and reserved, saves PICK movements and sets the order to DONE.
- Confirming a second time gives 409 and changes nothing.

### F7 ABC analysis
- An SQL query (GROUP BY) counts the order lines per article, also articles with 0.
- Sorted by count: A is about the first 80 % of all picks, B the next 15 %, C the rest.
- Articles that were never ordered are C. If there are no orders, everything is C.
- If an A article is not in zone A, we suggest a free location in zone A. Nothing is
  moved automatically.

### F8 KPIs and dashboard
- New orders per hour (last 24 hours)
- Number of open and finished orders
- Low stock warnings (available is below a limit that can be set, default 10)
- Fill level per zone = used locations / all locations of the zone
- Top 10 articles by number of order lines
- One dashboard page shows all of this and reloads by itself.

### F9 Export
- Stock list and pick lists can be downloaded as CSV. The file opens correctly in Excel.

### F10 Swagger
- All endpoints are shown in Swagger UI and can be tried there.

### F11 Emulation
- We can start it with a duration and orders per minute, stop it early and ask for the
  status.
- It creates random orders (some articles much more often than others). Then it picks and
  confirms them. It uses the same services as the REST API.
- The status shows created, rejected (not enough stock) and finished orders.
- Only one emulation can run at a time.

### F12 Tests, CI, README
- Unit tests for the pick route and the ABC analysis.
- Integration tests for the main endpoints with a real PostgreSQL.
- GitLab CI builds and tests on every push. No real secrets in the repo.
- README in English: how to start, screenshots and what could be better.

## 8. REST endpoints

| Method | Path | What it does | Errors |
|---|---|---|---|
| POST | /api/articles | create article | 400, 409 |
| GET | /api/articles | list articles | |
| GET | /api/locations | list storage locations | |
| POST | /api/stock | put stock into a location | 400, 404 |
| GET | /api/stock | list stock | |
| GET | /api/movements | stock history | |
| POST | /api/orders | create order and reserve stock | 400, 404, 409 |
| GET | /api/orders | list orders | |
| GET | /api/orders/{id} | one order with lines | 404 |
| POST | /api/orders/{id}/pick-list | create pick list | 404, 409 |
| GET | /api/pick-lists/{id} | show pick list | 404 |
| POST | /api/pick-lists/{id}/confirm | confirm picking | 404, 409 |
| GET | /api/abc-analysis | ABC classes and suggestions | |
| GET | /api/kpis | all KPIs | |
| GET | /api/export/stock.csv | stock export | |
| GET | /api/export/pick-lists/{id}.csv | pick list export | 404 |
| POST | /api/emulation/start | start emulation | 400, 409 |
| POST | /api/emulation/stop | stop emulation | |
| GET | /api/emulation/status | emulation status | |

Errors use the normal Spring `ProblemDetail` JSON format.

## 9. What we do not build

Login and roles, cloud, microservices, cancelling orders, returns, batch or expiry dates,
location capacity, several pickers or several orders in one walk, real hardware
(conveyors, scanners), AI features.
