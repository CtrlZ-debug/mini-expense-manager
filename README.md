# Mini Expense Manager

A small full-stack expense tracker built with React + TypeScript, Java 17, Spring Boot, Spring Data JPA, and MySQL. The persistence layer uses standard JPA and can also run against PostgreSQL by changing the datasource configuration.

## Features
- Add expenses manually (date, amount, vendor, description).
- Categorize expenses using vendor rules (case-insensitive vendor substring matching).
- Import multiple expenses from CSV.
- Flag an expense when its amount is **strictly greater than 3 × the average of the other expenses in the same category**.
- Dashboard: monthly category totals, top 5 vendors, anomaly count and anomaly list.

## Requirements
- Java 17+
- Maven 3.9+
- Node.js 20+
- Docker Desktop (recommended for MySQL)

## Run with Docker (database)
From the project root:
```bash
docker compose up -d
```
This starts MySQL on `localhost:3306`. Database: `expense_manager`, user: `expense_user`, password: `expense_pass`.

## Run backend
```bash
cd backend
mvn spring-boot:run
```
API: `http://localhost:8080`

## Run frontend
In another terminal:
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`.

## CSV format
The header row is required. Header names are case-insensitive:
```csv
date,amount,vendorName,description
2026-12-01,450,Swiggy,Lunch
2026-12-02,220,Uber,Cab ride
2026-12-03,1299,Amazon,Headphones
```
Date format: `yyyy-MM-dd`. Amount must be a positive number. Invalid rows are skipped and included in the import response error list.

## Main API endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/expenses` | Add an expense |
| GET | `/api/expenses` | List expenses |
| POST | `/api/expenses/import` | Upload CSV (`file` form field) |
| GET | `/api/dashboard?month=2026-12` | Dashboard summary for month |
| GET | `/api/rules` | List vendor rules |
| POST | `/api/rules` | Create/update vendor rule |

## Example requests
Add expense:
```json
{
  "date": "2026-12-14",
  "amount": 450.00,
  "vendorName": "Swiggy",
  "description": "Dinner"
}
```

Create a vendor rule:
```json
{
  "vendorPattern": "swiggy",
  "category": "Food"
}
```

## PostgreSQL
The application is database-agnostic at the JPA level. To use PostgreSQL, set:
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/expense_manager
SPRING_DATASOURCE_USERNAME=expense_user
SPRING_DATASOURCE_PASSWORD=expense_pass
SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver
```
and add the PostgreSQL JDBC driver dependency to `backend/pom.xml` (commented dependency is included).

## Notes / assumptions
- Vendor rules are matched by case-insensitive substring. The longest matching pattern wins, so a specific rule can override a broad one.
- Unmatched vendors are categorized as `Other`.
- The anomaly threshold is strict `>` (not `>=`) and compares against the average of other expenses in that category. If no other expense exists in the category, it is not flagged.
- This is an assignment-sized demo: no authentication, pagination, or production-grade migration tooling.
