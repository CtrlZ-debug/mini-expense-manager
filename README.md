# Mini Expense Manager

## 1. Project Overview

**Mini Expense Manager** is a full-stack web application developed to manage and track daily expenses. It allows users to add expenses manually, import multiple expenses through CSV files, automatically categorize expenses based on vendor names, and identify unusual spending using rule-based anomaly detection.

The application also provides a dashboard to monitor monthly spending, category-wise expenses, top vendors, and anomaly alerts.

## 2. Project Objective

The main objective of this project is to simplify expense tracking and help users understand their spending habits.

The application was developed to demonstrate full-stack development using React, TypeScript, Java Spring Boot, and Docker to run MySQL.

## 3. Technologies and Tools Used

| Technology / Tool | Purpose | Why We Used It |
|---|---|---|
| Java | Backend programming language | To implement application logic and business rules. |
| Spring Boot | Backend framework | To develop REST APIs and manage backend operations. |
| React | Frontend library | To create an interactive and responsive dashboard. |
| TypeScript | Frontend programming language | To provide type safety and reduce coding errors. |
| MySQL | Database | To store expense records and retrieve data. |
| Docker | Containerization | To run the MySQL database inside a container without installing and managing the database server directly on the host. |
| Maven | Build management tool | To manage Java dependencies and build the Spring Boot application. |
| REST API | Communication mechanism | To connect the React frontend with the Spring Boot backend. |
| VS Code | Code editor | To develop and manage the project. |
| Git/GitHub | Version control (if used) | To track code changes and maintain the project repository. |

## 4. Project Architecture

The application follows a three-layer architecture:

**Frontend → Backend → Database**

1. Frontend (React + TypeScript): Provides the user interface and sends API requests.
2. Backend (Java + Spring Boot): Processes requests, applies business logic, categorizes expenses, and performs anomaly detection.
3. Database (MySQL): Stores expense information.

Docker is used to run the MySQL database in a container.

## 5. Features

### 5.1 Manual Expense Entry
- Add expenses manually.
- Enter date, amount, vendor name, and description.
- Automatically assign expense categories based on vendor names.

### 5.2 CSV File Import
- Upload multiple expenses using a CSV file.
- Parse CSV records in the backend.
- Save imported expenses into MySQL.
- Display successful and failed import counts.

### 5.3 Automatic Expense Categorization
- Maintain vendor-to-category mapping.
- Automatically categorize expenses based on vendor names.
- Example:
  - Swiggy → Food
  - Amazon → Shopping
  - Uber → Travel

### 5.4 Anomaly Detection
- Implement rule-based anomaly detection.
- Identify expenses that exceed three times the average amount of other expenses in the same category.
- Flag unusual expenses as anomalies.
- Display anomaly counts and alerts on the dashboard.

### 5.5 Dashboard Summary
- Display total monthly spending.
- Show the total number of recorded expenses.
- Display category-wise monthly spending.
- Show the top five vendors based on total spending.
- Display anomaly counts and alerts.

## 6. How the Application Works

1. The user enters an expense manually or uploads a CSV file.
2. The React frontend sends the information to the Spring Boot backend through REST APIs.
3. The backend validates and processes the expense information.
4. The application automatically assigns a category based on the vendor mapping.
5. The expense information is stored in the MySQL database.
6. The anomaly detection logic checks whether the expense exceeds the defined threshold.
7. The backend provides the processed data to the frontend.
8. The dashboard displays monthly spending, category totals, top vendors, and anomaly alerts.

## 7. Project Structure

```text
mini-expense-manager/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/expensemanager/
│   │       │       ├── controller/
│   │       │       ├── service/
│   │       │       ├── repository/
│   │       │       ├── entity/
│   │       │       └── dto/
│   │       └── resources/
│   │
│   └── pom.xml
│
└── frontend/
    ├── src/
    ├── public/
    ├── package.json
    └── index.html
```

## 8. How to Run the Project

### Prerequisites
- Java 17+
- Maven
- Node.js and npm
- Docker Desktop
- VS Code

### Step 1: Start MySQL Using Docker

Start Docker Desktop.

Run your MySQL container using the Docker command configured for your project.

Example:

```bash
docker start expense-mysql
```

Check whether the container is running:

```bash
docker ps
```

*Note: Replace `expense-mysql` with your actual container name if different. If the container has not been created yet, it must first be created with the appropriate database, username, password, and port configuration.*

### Step 2: Start Spring Boot Backend

Open a terminal and navigate to the backend folder:

```powershell
cd backend
```

Run:

```powershell
mvn spring-boot:run
```

Backend runs at:

```text
http://localhost:8080
```

### Step 3: Start React Frontend

Open another terminal and navigate to the frontend folder:

```powershell
cd frontend
```

Install dependencies if required:

```powershell
npm install
```

Start the frontend:

```powershell
npm run dev
```

Frontend runs at:

```text
http://localhost:5174
```

### Step 4: Open the Application

Open your browser and visit:

```text
http://localhost:5174/
```

## 9. Technologies Summary

- Frontend: React + TypeScript
- Backend: Java + Spring Boot
- Database: MySQL
- Database Environment: Docker
- Build Tool: Maven
- API Communication: REST APIs

## 10. Future Enhancements

- Edit and delete expense functionality.
- Expense search and filtering.
- Interactive charts and graphs.
- User authentication and authorization.
- Improved anomaly detection.
- Monthly and yearly expense reports.

## 11. Assumptions Made

- Each expense must have a valid date, positive amount, and vendor name.
- Vendor names are matched against predefined vendor-to-category mappings.
- Vendors not found in the mapping are assigned to the "Other" category.
- An expense is flagged as an anomaly when its amount exceeds three times the average expense for its category.
- CSV files must contain the required columns: date, amount, vendorName, and description.
- Dashboard summaries are calculated using the selected month.
- Top vendors are determined by their total spending.
- Anomaly detection is based on available historical expense records.

## 12. Conclusion

Mini Expense Manager demonstrates the development of a full-stack expense tracking application using modern web technologies.

It combines React and TypeScript for the frontend, Java Spring Boot for backend development, and MySQL with Docker for database management.

The application simplifies expense management through automated categorization, CSV imports, dashboard summaries, and rule-based anomaly detection.
