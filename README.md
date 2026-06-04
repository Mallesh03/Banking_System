# JDBC Banking System (Console-Based)

A pure Java console application that performs customer account management and banking operations using JDBC with MySQL.

## Tech Stack

- Java
- JDBC
- MySQL
- Console application using `Scanner`

## Project Structure

```text
src/
├── TestConnection.java
├── model/
│   └── Customer.java
├── dao/
│   └── CustomerDAO.java
├── service/
│   └── BankingService.java
├── util/
│   └── DBConnection.java
└── Main.java

.vscode/
├── launch.json
└── settings.json

lib/
└── mysql-connector-j.jar

sql/
└── setup.sql
```

## Features

1. Add Customer
2. View Customer by ID
3. View All Customers
4. Update Customer
5. Delete Customer
6. Deposit Money
7. Withdraw Money (with insufficient balance check)
8. Check Balance
9. Transfer Money (JDBC transaction management with commit/rollback)

## Database Details

- Database Name: `bankingdb`
- Uses existing tables:
  - `customers`
  - `transactions`

> Note: This project does **not** create tables in Java code. It directly uses the existing schema.

## MySQL JDBC Driver Requirement

Download MySQL Connector/J and add it to your project's classpath:

- Recommended JAR: `mysql-connector-j-8.x.x.jar`
- Official download: https://dev.mysql.com/downloads/connector/j/

## Configuration

Open `src/util/DBConnection.java` and update:

- `USERNAME`
- `PASSWORD`

Example:

```java
private static final String URL = "jdbc:mysql://localhost:3306/bankingdb";
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password";
```

## How to Run 

1. Open VScode.
2. Click **Open** and select the project folder.
3. Add `mysql-connector-j-8.x.x.jar` to project libraries:
   - File -> Project Structure -> Modules -> Dependencies -> `+` -> JARs or Directories.
4. Ensure `src` is marked as **Sources Root**.
5. Update DB credentials in `DBConnection.java`.
6. Run `Main.java`.


## Compile and Run from Terminal (Optional)

From project root:

```bash
javac -cp ".:lib/mysql-connector-j-8.x.x.jar" -d out $(find src -name "*.java")
java -cp "out:lib/mysql-connector-j-8.x.x.jar" Main
```

On Windows, replace `:` with `;` in classpath.

## Transaction Management

The transfer operation uses JDBC transaction management:

- `conn.setAutoCommit(false)`
- `conn.commit()` on success
- `conn.rollback()` on failure

Deposit and withdraw are also handled safely with transaction boundaries and transaction logging.

## Author

Advanced Java Assignment - JDBC Banking System
