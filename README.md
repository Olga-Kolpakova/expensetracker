# Expense Tracker

A simple Spring Boot + HSQLDB application for tracking personal expenses.

Each expense entry contains the amount, date, category, and an optional user comment. The application allows you to view your expenses, add new ones, update existing entries, and delete those you no longer need. Whenever changes are made, the total account balance is automatically recalculated to reflect the latest data.

The project illustrates a clean Controller → Service → Repository architecture, makes use of externalized SQL scripts (schema.sql, data.sql), relies on an in-memory HyperSQL (HSQLDB) database, and provides an IntelliJ-friendly setup.

## Table of Contents

1. [Description](#description)
2. [Prerequisites](#prerequisites)
3. [Getting Started](#getting-started)
    - [Clone the repository](#clone-the-repository)
    - [Build & Run (IntelliJ IDEA)](#build--run-intellij-idea)
4. [Swagger UI](#swagger-ui)
5. [Configuration](#configuration)
6. [Database Initialization](#database-initialization)
7. [Database Structure](#database-structure)
8. [Available Endpoints](#available-endpoints)
9. [Project Structure](#project-structure)

## Description

This project is a simple Expense Tracker with basic CRUD operations:

- Find an expense by ID
- List all expenses
- Add an expense
- Update an existing expense
- Delete an expense

They demonstrate how layers connect, how to externalize SQL scripts (`schema.sql`, `data.sql`), and how to work with an in-memory HSQLDB.

## Prerequisites

- Java 21
- Gradle (or use the included `gradlew`)
- IntelliJ IDEA (optional, but recommended)

## Getting Started

### Clone the repository

**Via IntelliJ IDEA**
1. Open IntelliJ IDEA.
2. From the Welcome screen (or File menu), choose _New ▸ Project from Version Control..._
3. In the dialog that appears, paste https://github.com/Olga-Kolpakova/expensetracker.git into the URL field.
4. Select your desired local directory and click _Clone_.
5. Once the clone completes, IntelliJ will open the project — allow it to import/reload the Gradle settings.

**Via command line**
```
git clone https://github.com/Olga-Kolpakova/expensetracker.git
```

### Build & Run (IntelliJ IDEA)

1. Open the project
* In IntelliJ IDEA, select _File ▸ Open…_ and choose the project’s root folder (containing `build.gradle`).
* IntelliJ will automatically reload the Gradle project. If you encounter any issues, click the “Refresh” icon in the Gradle tool window to force a manual reload.
2. Run the application
* In the Project tool window, navigate to `src/main/java/io/github/olgakolpakova/expensetracker/ExpensetrackerApplication.java`. 
* Click the green ▶︎ icon next to the main method, or right-click and choose _Run 'Expensetracker....main()'_.
3. Verify startup
* The console should show Spring Boot starting on port 8080.
* Open your browser to Swagger UI page [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) to confirm the server is running.
4. Stop the server
* Click the red ■ icon in the Run tool window, or press Ctrl + F2 (Windows/Linux) or ⌘ + F2 (macOS).

## Swagger UI

After startup, browse your OpenAPI docs at:  
[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

## Configuration

All runtime settings live in `src/main/resources/application.properties`.

## Database Initialization

On startup, Spring Boot will automatically run any `schema.sql` and `data.sql` files found on the classpath (i.e., in `src/main/resources`) to build and seed your HSQLDB schema.

### schema.sql
* Defines database tables, constraints, indexes, etc.

### data.sql
* Populates database tables with initial or sample data. 
* Executed immediately after `schema.sql`, so all referenced tables already exist.

## Database Structure

![img.png](docs/ERD.png)

## Available Endpoints

| Method | Path                 | Description                                                          |
|--------|----------------------|----------------------------------------------------------------------|
| GET    | /expense/{expenseId} | Finds an expense by its ID                                           |
| GET    | /expenses            | Returns a list of all expenses                                       |
| POST   | /expense             | Adds a new expense to the database and updates the account balance   |
| PUT    | /expense/{expenseId} | Updates an existing expense and adjusts account balance if necessary |
| DELETE | /expense/{expenseId} | Deletes an expense by its ID and updates the account balance         |

## Project Structure

```
expensetracker/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io.github.olgakolpakova.expensetracker/
│   │   │       ├── controller/        # REST controllers & DTOs
│   │   │       ├── infrastructure/    # Technical infrastructure (database configuration, global error handling)
│   │   │       ├── persistance/       # JPA entities, repositories, mappers
│   │   │       ├── service/           # Business-logic services
│   │   │       └── ExpensetrackerApplication.java
│   │   └── resources/
│   │       ├── application.properties # Spring configuration
│   │       ├── schema.sql             # DDL for HSQLDB schema
│   │       └── data.sql               # Initial seed data
│   └── test/
│       └── java/
│           └── io.github.olgakolpakova.expensetracker/
│               └── ExpensetrackerApplicationTests.java
├── build.gradle                       # Gradle build script
├── settings.gradle                    # Gradle settings
├── gradlew / gradlew.bat              # Gradle wrapper
├── .gitignore                         # Files to ignore in Git
├── .gitattributes                     # Git attributes
├── HELP.md                            # Project help & notes
```
