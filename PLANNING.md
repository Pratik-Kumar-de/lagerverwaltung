# lagerverwaltung - Planning

## Milestones

| Milestone | Due date |
|---|---|
| M1 Setup & data model | 23.12.2026 |
| M2 Orders & stock | 25.12.2026 |
| M3 Picking & ABC analysis | 27.12.2026 |
| M4 KPI dashboard, export, Swagger | 29.12.2026 |
| M5 Emulation, CI, README | 31.12.2026 |

## M1 Setup & data model (due 23.12.2026)

### #1 Project setup with Spring Boot and Docker Compose (ca. 2.5 h)
Create the Maven project (Java 21) with packages for the layers. Add a Dockerfile and a
Docker Compose file with PostgreSQL. Add springdoc now, so we can try endpoints early.

- [ ] `docker compose up` starts the database and the app
- [ ] There is a second database `lager_test` for tests
- [ ] Swagger UI opens in the browser
- [ ] `mvn verify` runs without errors

### #2 Database schema (ca. 2 h)
Write `schema.sql` with all tables, keys, constraints and indexes.

- [ ] All tables from SPEC.md section 5 are created
- [ ] Unique, foreign key and check constraints are in the database
- [ ] A second start of the app gives no error

### #3 Entities and repositories (ca. 2 h)
Write JPA entities that fit the tables. Add repositories where we need them.

- [ ] The app starts with `ddl-auto=validate`
- [ ] Relations between entities are mapped
- [ ] Status and movement type are enums

### #4 Test data (ca. 1.5 h)
Write `data.sql` with locations, articles and stock.

- [ ] 100 locations in zones A, B and C like in SPEC.md section 6
- [ ] 50 articles with stock
- [ ] A restart does not create data twice

## M2 Orders & stock (due 25.12.2026)

### #5 Article and location endpoints with error handling (ca. 2 h)
Create and list articles, list locations. Handle errors in one place and return them as
`ProblemDetail`.

- [ ] POST and GET /api/articles work, GET /api/locations works
- [ ] A sku that already exists gives 409, empty fields give 400

### #6 Put stock into a location and save the history (ca. 2 h)
We can add stock to a location. Every change is written to `stock_movement`.

- [ ] POST /api/stock creates or increases stock
- [ ] A PUT_IN movement with name, time and amount is saved
- [ ] GET /api/stock and GET /api/movements work

### #7 Create orders and reserve stock (ca. 3 h)
A new order reserves its stock in one transaction. A row lock stops double booking.

- [ ] Stock is reserved from the front locations first
- [ ] Not enough stock gives 409 with sku, requested and available amount
- [ ] A rejected order leaves nothing in the database
- [ ] RESERVE movements and reservation rows are saved
- [ ] GET /api/orders and GET /api/orders/{id} work

### #8 Integration tests for articles, stock and orders (ca. 1 h)
Tests run against the `lager_test` database.

- [ ] Tests for a good order, a rejected order and a double sku
- [ ] Two orders at the same time cannot both get the last items

## M3 Picking & ABC analysis (due 27.12.2026)

### #9 Pick list with snake route (ca. 3 h)
Create a pick list, sort it into a walking route and calculate the distance.

- [ ] POST /api/orders/{id}/pick-list and GET /api/pick-lists/{id} work
- [ ] A second pick list for the same order gives 409
- [ ] The answer shows the distance before and after sorting
- [ ] Unit tests for sorting and distance

### #10 Confirm picking (ca. 1.5 h)
Confirming takes the items out of stock and finishes the order.

- [ ] Quantity and reserved go down, PICK movements are saved, order is DONE
- [ ] Confirming twice gives 409 and changes nothing
- [ ] Integration test for the whole way: order, pick list, confirm

### #11 ABC analysis (ca. 2.5 h)
Count the order lines per article with SQL. Set the class A, B or C in Java.

- [ ] GET /api/abc-analysis returns count, share and class per article
- [ ] Articles without orders are C
- [ ] Unit tests for the limits 80 % and 95 %, and for "no orders"

### #12 Location suggestions for A articles (ca. 1 h)
If an A article is far back, suggest a free location in zone A.

- [ ] Each suggestion shows the article, the current and the suggested location
- [ ] The same location is not suggested twice
- [ ] Nothing is moved automatically

## M4 KPI dashboard, export, Swagger (due 29.12.2026)

### #13 KPI endpoint (ca. 3 h)
One endpoint returns all KPIs. SQL queries calculate them.

- [ ] Orders per hour, open and finished orders
- [ ] Low stock warnings and fill level per zone
- [ ] Top 10 articles
- [ ] Integration test for the endpoint

### #14 Dashboard page (ca. 2 h)
A simple HTML page that shows the data from the KPI endpoint.

- [ ] All KPIs are visible
- [ ] The page reloads the data every few seconds

### #15 CSV export (ca. 2 h)
Download the stock list and a pick list. Excel only if there is time.

- [ ] Both files open correctly in Excel (columns and umlauts)
- [ ] Text with the separator in it does not break the columns

### #16 Swagger descriptions (ca. 1 h)
Add short descriptions, so the API is easy to understand and try.

- [ ] Every endpoint has a group and a short summary
- [ ] Request fields have example values

## M5 Emulation, CI, README (due 31.12.2026)

### #17 Emulator (ca. 3 h)
Creates random orders for some minutes, then picks and confirms them.

- [ ] Start, stop and status endpoints work
- [ ] Some articles are ordered much more often than others
- [ ] Rejected orders are counted and the run goes on
- [ ] A second start while it runs gives 409

### #18 GitLab CI pipeline (ca. 1.5 h)
Build and test on every push, with a PostgreSQL service.

- [ ] The pipeline is green on GitLab
- [ ] No real secrets in the repo

### #19 Missing tests and cleanup (ca. 1.5 h)
Add missing tests and delete code we do not use.

- [ ] Every main endpoint has at least one integration test
- [ ] `mvn verify` is green
- [ ] Comments are short and explain why

### #20 README with screenshots (ca. 2 h)
Write the README.

- [ ] What it is, why I built it, how to start, what I would improve
- [ ] Screenshots of dashboard, Swagger and pipeline
- [ ] The start steps work on a fresh clone

## How we work

- One issue at a time. Close it only when all boxes are checked.
- Push after every finished issue, so GitLab shows the real progress.
- If M3 is not done by its due date, we drop things in this order:
  1. Excel export
  2. #12 location suggestions
  3. #16 Swagger examples and dashboard styling
