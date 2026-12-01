# Redis Book Management System

**A Java-Based NoSQL Application Using Redis and Jedis**

Developed as part of **Advanced Databases (BDA) – Laboratory 8**  
Master 1 – Data Science | Academic Year 2026–2027 | Semester 1

---

## 1. Project Overview

The **Redis Book Management System** is a Java-based application developed to demonstrate the integration of a NoSQL database with a Java application using the Jedis client library.

The system provides an interactive command-line interface (CLI) that enables users to manage a collection of books stored in Redis.

The application implements the four fundamental database operations:

- **Create:** Add a new book to the database.
- **Read:** Retrieve a book by its unique identifier or display all stored books.
- **Update:** Modify the information of an existing book.
- **Delete:** Remove a book from the database using its identifier.

The primary objective is to demonstrate practical interaction with Redis through Java, including database connectivity, data storage, retrieval, modification, and deletion.

## 2. Technologies and Tools

The project uses the following technologies:

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Application development |
| Apache Maven | 3.9+ | Dependency and project management |
| Redis | 7 | NoSQL data storage |
| Jedis | 3.6.0 | Java client for Redis |
| Docker | Desktop / Redis container | Redis deployment and execution |
| NetBeans | 32 | Java development environment |

## 3. System Architecture

The application is organized into four main Java classes, each with a specific responsibility.

| Component | Responsibility |
|---|---|
| `Main.java` | Provides the interactive command-line interface and handles user input. |
| `Book.java` | Defines the Book entity and its attributes, including constructors, getters, setters, and string representation. |
| `BookService.java` | Implements the application's CRUD operations and communicates with Redis through Jedis. |
| `RedisConfig.java` | Centralizes Redis connection configuration and provides connection testing functionality. |

### Application Workflow

The application follows this general execution flow:

1. The user selects an operation from the main menu.
2. The `Main` class collects and validates the required input.
3. The `BookService` class executes the requested operation.
4. Jedis establishes communication with the Redis server.
5. Redis processes the requested command and stores or returns the data.
6. The application displays the operation result to the user.

## 4. Redis Data Model

### 4.1 Redis Hashes

The application uses **Redis Hashes** to represent individual books.

A Redis Hash stores multiple field-value pairs under a single key, making it suitable for representing structured objects.

Each book is stored using the following key naming convention:

```text
book:<id>
```

For example:

```text
book:102
```

### 4.2 Book Attributes

Each book is represented by the following fields:

| Field | Data Type | Description |
|---|---|---|
| `id` | String | Unique book identifier |
| `title` | String | Title of the book |
| `author` | String | Author's name |
| `category` | String | Book category or subject |
| `publicationYear` | String | Year of publication, stored as a string in Redis |

### 4.3 Example Redis Representation

A book can be represented conceptually as follows:

```text
Key: book:102

id                → 102
title             → Clean Code
author            → Robert C. Martin
category          → Software Engineering
publicationYear   → 2008
```

This structure allows the application to retrieve and update individual book records using Redis Hash commands.

## 5. Functional Implementation

The system implements the following operations through the `BookService` class.

### 5.1 Create – Add a Book

The application allows users to add a new book by providing its identifier, title, author, category, and publication year.

Before insertion, the system checks whether the identifier already exists to prevent duplicate records.

The book is then stored in Redis using the `HSET` command.

### 5.2 Read – Retrieve Books

The application supports two retrieval operations:

- **Retrieve by ID:** Uses the `HGETALL` command to retrieve all fields associated with a specific book.
- **Retrieve all books:** Identifies stored book keys and retrieves their corresponding hash data.

If the requested book does not exist, the application displays an appropriate message.

### 5.3 Update – Modify a Book

Users can update an existing book by specifying its identifier and entering the new information.

The application first verifies that the book exists. It then updates the corresponding Redis Hash using `HSET`.

### 5.4 Delete – Remove a Book

Users can delete a book by providing its unique identifier.

The application uses the Redis `DEL` command to remove the corresponding key.

The system reports whether the deletion was successful or whether the requested book could not be found.

## 6. Input Validation and Error Handling

Basic input validation is implemented to improve application reliability and prevent invalid operations.

The application handles the following cases:

- Empty text fields are rejected.
- Publication years must be positive integers.
- Duplicate book identifiers are not accepted.
- Attempts to update or delete non-existent books are handled appropriately.
- Searches for non-existent books return a clear message.

## 7. Requirements

Before running the application, ensure that the following software is installed:

- Java Development Kit (JDK) 17 or compatible.
- Apache Maven 3.9 or later.
- Docker Desktop.
- A Redis 7 server instance.

The project uses Maven to manage its dependencies, including Jedis 3.6.0.

## 8. Installation and Execution

### 8.1 Clone the Repository

```powershell
git clone https://github.com/islam890/BDA-Lab8-Redis-Book-Management.git

cd BDA-Lab8-Redis-Book-Management
```

### 8.2 Start the Redis Server

If the Redis Docker container has already been created, start it using:

```powershell
docker start redis-server
```

If a Redis container has not yet been created, create and start one using:

```powershell
docker run -d --name redis-server -p 6379:6379 redis:7-alpine
```

### 8.3 Verify the Redis Connection

Open the Redis CLI:

```powershell
docker exec -it redis-server redis-cli
```

Execute the following command:

```redis
PING
```

Expected response:

```text
PONG
```

The `PONG` response confirms that the Redis server is running and responding to requests.

### 8.4 Compile the Project

From the project root directory, execute:

```powershell
mvn clean compile
```

Maven resolves the required dependencies and compiles the Java source files.

### 8.5 Run the Application

Execute the following command:

```powershell
mvn exec:java "-Dexec.mainClass=com.bda.Main"
```

The interactive menu will appear in the terminal.

## 9. Application Interface

The application provides the following command-line menu:

```text
======================================
     REDIS BOOK MANAGEMENT SYSTEM
======================================

------------- MAIN MENU -------------
1. Add a new book
2. View all books
3. Search for a book
4. Update a book
5. Delete a book
0. Exit
-------------------------------------
```

Users can select an operation by entering its corresponding number.

## 10. Screenshots and Demonstration

The following screenshots illustrate the main application operations.

### 10.1 Main Menu

![Main Menu](screenshots/01-main-menu.png)

### 10.2 Create and Read Operations

![Create and Read](screenshots/02-create-read.png)

### 10.3 Update Operation

![Update Book](screenshots/03-update-book.png)

### 10.4 Delete Operation

![Delete Book](screenshots/04-delete-book.png)

## 11. Testing and Verification

The application was executed and tested to verify the correct implementation of its main functionalities.

The following test scenarios were performed:

| Test Case | Expected Result | Status |
|---|---|---|
| Add a new book | Book is stored successfully in Redis. | Passed |
| Display all books | Stored books are displayed. | Passed |
| Search by ID | The corresponding book is retrieved. | Passed |
| Update an existing book | Book information is modified. | Passed |
| Delete an existing book | The corresponding Redis key is removed. | Passed |
| Search after deletion | The deleted book is reported as not found. | Passed |
| Submit empty text input | Invalid input is rejected. | Passed |
| Add a duplicate ID | Duplicate record is rejected. | Passed |

The project was successfully compiled and executed using Maven, Java, Redis, and Jedis.

## 12. Project Structure

The repository is organized as follows:

```text
BDA-Lab8-Redis-Book-Management/
│
├── docs/
│   └── Redis_Book_Management_Report.pdf
│
├── screenshots/
│   ├── 01-main-menu.png
│   ├── 02-create-read.png
│   ├── 03-update-book.png
│   └── 04-delete-book.png
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── bda/
│       │           ├── Main.java
│       │           ├── Book.java
│       │           ├── BookService.java
│       │           └── RedisConfig.java
│       │
│       └── resources/
│
├── .gitignore
├── pom.xml
└── README.md
```

## 13. Conclusion

The Redis Book Management System demonstrates how a Java application can interact with a NoSQL database using the Jedis client library.

Through this laboratory project, the fundamental concepts of Redis data storage and manipulation were applied in a practical context.

The implementation provides a functional example of CRUD operations using Redis Hashes, while demonstrating database connectivity, data validation, and basic application architecture.

This project reinforces the practical understanding of NoSQL database concepts and the integration of Redis into Java-based applications.

---

## Academic Information

| Item | Details |
|---|---|
| Module | Advanced Databases (BDA) |
| Laboratory | Lab 8 – Redis |
| Academic Program | Master 1 – Data Science |
| Academic Year | 2026–2027 |
| Semester | S1 |
| Institution | University of Constantine 2 – Abdelhamid Mehri |