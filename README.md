# Redis Book Management System

**A Java-Based NoSQL Application Using Redis and Jedis**

Developed as part of **Advanced Databases (BDA) – Laboratory 8**  
Master 1 – Data Science | Academic Year 2026–2027 | Semester 1

---

## 1. Project Overview

The **Redis Book Management System** is a Java-based application developed to demonstrate the integration of a NoSQL database with a Java application using the Jedis client library.

The application provides an interactive command-line interface (CLI) for managing books stored in Redis.

It implements:

- **CRUD Operations:** Create, read, update, and delete books.
- **Advanced Search:** Search books by ID, title, author, category, and publication year range.
- **Secondary Indexing:** Use Redis Sets and Sorted Sets to support efficient search operations.
- **Statistics & Analytics:** Display collection statistics, category distribution, author distribution, and publication-year information.
- **Data Persistence:** Use Redis RDB snapshots to preserve data across server restarts.

The main objective is to apply Redis data structures and commands in a practical Java application.

## 2. Technologies and Tools

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Application development |
| Apache Maven | 3.9+ | Dependency and project management |
| Redis | 7 | NoSQL data storage |
| Jedis | 3.6.0 | Java client for Redis |
| JUnit Jupiter | 5.11.4 | Automated testing |
| Docker Desktop | — | Redis deployment |
| NetBeans | 32 | Development environment |

## 3. System Architecture

The application is organized into four main Java classes.

| Component | Responsibility |
|---|---|
| `Main.java` | Provides the CLI, displays menus, and handles user input. |
| `Book.java` | Represents a book and its attributes. |
| `BookService.java` | Implements CRUD operations, indexing, searching, and statistics. |
| `RedisConfig.java` | Manages Redis connections and database selection. |

### Application Workflow

1. The user selects an operation from the main menu.
2. `Main` collects and validates the required input.
3. `BookService` processes the requested operation.
4. Jedis communicates with the Redis server.
5. Redis executes the corresponding commands.
6. The application displays the result.

## 4. Redis Data Model

The application uses Redis data structures to store books and organize searchable indexes.

### 4.1 Redis Hashes – Book Records

Each book is stored as a Redis Hash.

**Key naming convention:**

```text
book:<id>
```

Example:

```text
book:B001
```

A book contains the following fields:

| Field | Type | Description |
|---|---|---|
| `id` | String | Unique book identifier |
| `title` | String | Book title |
| `author` | String | Author's name |
| `category` | String | Book category |
| `publicationYear` | String | Publication year |

Example Redis representation:

```text
Key: book:B001

id                -> B001
title             -> Clean Code
author            -> Robert C. Martin
category          -> Software Engineering
publicationYear   -> 2008
```

Redis Hashes allow the application to store and retrieve multiple fields under a single key.

### 4.2 Redis Sets – Secondary Indexes

The application uses Redis Sets as secondary indexes for:

- Book titles
- Authors
- Categories

The key naming conventions are:

```text
idx:title:<normalized-title>
idx:author:<normalized-author>
idx:category:<normalized-category>
```

Each Set contains the IDs of books matching the indexed value.

For example, a category index can contain:

```text
Key: idx:category:software engineering

Members:
B001
B004
```

Sets allow the application to retrieve matching book IDs without scanning every book record.

Text values are normalized before indexing and searching to provide consistent matching.

### 4.3 Redis Sorted Sets – Publication Year Index

A Redis Sorted Set is used to index publication years.

```text
Key: idx:year
```

Each member is a book ID, and its score represents the publication year.

Example:

| Member | Score |
|---|---:|
| B003 | 1999 |
| B001 | 2008 |
| B002 | 2018 |
| B004 | 2018 |

This structure supports publication-year range searches using sorted-set score queries.

### 4.4 Index Maintenance

When a book is added, updated, or deleted, the corresponding secondary indexes are maintained.

- Adding a book inserts its ID into the relevant indexes.
- Updating a book removes its previous index memberships and inserts the new ones.
- Deleting a book removes its record and associated index memberships.

Redis transactions using `WATCH`, `MULTI`, and `EXEC` are used in the relevant write operations to help maintain consistency.

## 5. Functional Implementation

### 5.1 Create – Add a Book

The user provides:

- Book ID
- Title
- Author
- Category
- Publication year

The application checks whether the ID already exists.

If it does not exist, the book Hash and its index memberships are created.

### 5.2 Read – Retrieve Books

The application supports:

- Retrieving a book by ID.
- Displaying all stored books.

Book records are stored as Redis Hashes and retrieved using Jedis commands.

The application uses Redis `SCAN` to iterate over book keys when retrieving the complete collection.

### 5.3 Advanced Search

The search functionality supports:

| Search Criterion | Redis Structure |
|---|---|
| Book ID | Redis Hash |
| Title | Redis Set |
| Author | Redis Set |
| Category | Redis Set |
| Publication year range | Redis Sorted Set |

This approach demonstrates how secondary indexes can improve data retrieval without requiring a full collection scan for every search.

### 5.4 Update – Modify a Book

Users can modify an existing book by providing its ID and entering the updated information.

The application:

1. Verifies that the book exists.
2. Retrieves its previous values.
3. Removes its old index memberships.
4. Updates the Redis Hash.
5. Adds its new index memberships.

### 5.5 Delete – Remove a Book

Users can delete a book using its unique ID.

The application removes:

- The book Hash.
- Its title index membership.
- Its author index membership.
- Its category index membership.
- Its publication-year index membership.

### 5.6 Statistics & Analytics

The application provides collection-level statistics, including:

- Total number of books.
- Number of distinct categories.
- Number of distinct authors.
- Books per category.
- Books per author.
- Oldest publication year.
- Newest publication year.
- Average publication year.
- Most represented category.

## 6. Input Validation and Error Handling

The application implements basic validation to prevent invalid user operations.

Examples include:

- Empty text fields are rejected.
- Publication years must be positive integers.
- Duplicate book IDs are rejected.
- Updating or deleting a non-existent book is handled.
- Invalid year ranges are rejected by the CLI.
- Searches for non-existent records are handled appropriately.

## 7. Redis Persistence

Redis supports persistence through RDB snapshots.

The project uses the Redis RDB persistence mechanism to save the in-memory dataset into a file named:

```text
dump.rdb
```

In the Docker environment, the Redis data directory is:

```text
/data
```

A Docker Volume is mounted at this location to preserve Redis data independently of the container lifecycle.

The persistence mechanism was verified by:

1. Executing `BGSAVE` to trigger a background snapshot.
2. Checking `INFO persistence` for a successful save status.
3. Restarting the Redis container.
4. Verifying that the stored database keys and book records remained available.

AOF persistence is disabled in the current configuration.

## 8. Requirements

Before running the application, ensure that the following software is installed:

- JDK 17 or compatible.
- Apache Maven 3.9 or later.
- Docker Desktop.
- Redis 7 running in a Docker container.

Maven automatically manages the required Java dependencies.

## 9. Installation and Execution

### 9.1 Clone the Repository

```powershell
git clone https://github.com/islam890/BDA-Lab8-Redis-Book-Management.git

cd BDA-Lab8-Redis-Book-Management
```

### 9.2 Start Redis

If the Redis container already exists:

```powershell
docker start redis-server
```

For a new environment, create a container with a named persistent volume:

```powershell
docker run -d --name redis-server -p 6379:6379 -v redis-data:/data redis:7-alpine
```

### 9.3 Verify the Redis Connection

```powershell
docker exec -it redis-server redis-cli
```

Execute:

```redis
PING
```

Expected response:

```text
PONG
```

### 9.4 Compile the Project

```powershell
mvn clean compile
```

### 9.5 Run the Application

```powershell
mvn exec:java "-Dexec.mainClass=com.bda.Main"
```

The interactive application menu will appear in the terminal.

**Database configuration:** The application uses Redis DB1 by default. Maven tests use DB2 to isolate test data from the application's database.

## 10. Application Interface

The main menu provides the following operations:

```text
======================================
     REDIS BOOK MANAGEMENT SYSTEM
======================================

------------- MAIN MENU -------------
1. Add a new book
2. View all books
3. Advanced Search
4. Update a book
5. Delete a book
6. Statistics & Analytics
0. Exit
-------------------------------------
```

The Advanced Search option provides additional search criteria, including ID, title, author, category, and publication-year range.

## 11. Screenshots and Demonstration

The `screenshots/` directory contains seven screenshots demonstrating the application's main interface and functionality.

### 11.1 Main Menu

![Main Menu](screenshots/01-main-menu.png)

### 11.2 Create and Read Operations

**Adding a New Book**

![Create Book](screenshots/02.1-create-read.png)

**Viewing All Books**

![View All Books](screenshots/02.2-view-all-books.png)

### 11.3 Advanced Search

![Advanced Search](screenshots/03-advanced-search.png)

### 11.4 Update Operation

![Update Book](screenshots/04-update-book.png)

### 11.5 Delete Operation

![Delete Book](screenshots/05-delete-book.png)

### 11.6 Statistics and Analytics

![Statistics and Analytics](screenshots/06-statistics-analytics.png)

## 12. Testing and Verification

Automated tests are implemented using JUnit 5.

The test suite currently covers six scenarios:

| Test Case | Verification |
|---|---|
| Add and retrieve a book | Checks that all book fields are stored and retrieved correctly. |
| Duplicate ID | Ensures duplicate identifiers are rejected. |
| Update and indexes | Checks that updates maintain the relevant indexes. |
| Delete and indexes | Checks that deletion removes the record and index memberships. |
| Normalized text search | Verifies case- and whitespace-normalized searching. |
| Publication-year range | Verifies inclusive year-range search. |

Run the automated tests using:

```powershell
mvn clean test
```

**Latest verification result:**

```text
Tests run: 6
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Tests run against Redis DB2, keeping the application's DB1 data separate.

## 13. Project Structure

```text
BDA-Lab8-Redis-Book-Management/
│
├── docs/
│   └── Redis_Book_Management_Report.pdf
│
├── screenshots/
│   ├── 01-main-menu.png
│   ├── 02.1-create-read.png
│   ├── 02.2-view-all-books.png
│   ├── 03-advanced-search.png
│   ├── 04-update-book.png
│   ├── 05-delete-book.png
│   └── 06-statistics-analytics.png
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/bda/
│   │           ├── Main.java
│   │           ├── Book.java
│   │           ├── BookService.java
│   │           └── RedisConfig.java
│   │
│   └── test/
│       └── java/
│           └── com/bda/
│               └── BookServiceTest.java
│
├── .gitignore
├── pom.xml
└── README.md
```

## 14. Conclusion

The Redis Book Management System demonstrates the integration of Java and Redis through the Jedis client library.

The project applies Redis Hashes for book records, Sets for secondary indexing, and Sorted Sets for publication-year searches.

It also demonstrates CRUD operations, index maintenance, Redis transactions, collection statistics, automated testing, and RDB persistence.

The project provides a practical application of NoSQL database concepts covered in the Advanced Databases laboratory.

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
