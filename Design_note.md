# Design Note – Mini Expense Manager

### 1. Rule-Based Categorization
Implemented vendor-to-category mapping in the backend. Vendors like Swiggy are automatically categorized as Food, Amazon as Shopping, and Uber as Travel. Unknown vendors are assigned to Other.

### 2. Anomaly Detection
Implemented anomaly detection in ExpenseService.java by calculating the average expense for the same category. An expense is flagged when its amount exceeds 3 times the category average.

### 3. Data Model
Used Java entities, Spring Data JPA repositories, and MySQL to store expense details, including date, amount, vendor name, description, category, and anomaly status.

### 4. CSV Processing
Implemented CSV upload to read multiple expense records, validate required fields, apply vendor-based categorization, and save records in the database.

### 5. Dashboard
Developed REST APIs to calculate monthly category-wise spending, identify the top five vendors by total spending, and display detected anomalies.

### 6. Trade-offs
Used predefined vendor-category rules instead of machine learning to keep categorization simple and predictable. Anomaly detection uses category-wise historical averages rather than advanced statistical models.