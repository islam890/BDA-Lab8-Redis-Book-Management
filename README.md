\# Redis Book Management System



A Java-based Book Management System developed for \*\*Advanced Databases (BDA) – Lab 8\*\*, using Redis as a NoSQL database and Jedis as the Java Redis client.



\## Project Overview



This application allows users to manage a collection of books through an interactive command-line interface.



It implements the four fundamental CRUD operations:



\- \*\*Create:\*\* Add a new book.

\- \*\*Read:\*\* Retrieve a book by ID or display all books.

\- \*\*Update:\*\* Modify an existing book.

\- \*\*Delete:\*\* Remove a book by ID.



\## Technologies



| Technology | Version / Usage |

|---|---|

| Java | 17 |

| Maven | 3.9+ |

| Redis | 7 |

| Jedis | 3.6.0 |

| Docker | Redis containerization |



\## Architecture



The application follows a simple layered structure:



\- `Main.java`: Interactive command-line interface.

\- `Book.java`: Book entity and attributes.

\- `BookService.java`: CRUD operations and business logic.

\- `RedisConfig.java`: Redis connection configuration.



\## Redis Data Structure



Books are stored using \*\*Redis Hashes\*\*.



Each book has a unique key following this naming convention:



`book:<id>`



Example:



`book:102`



Each Redis Hash stores the following fields:



| Field | Description |

|---|---|

| id | Unique book identifier |

| title | Book title |

| author | Book author |

| category | Book category |

| publicationYear | Year of publication |



\## Requirements



\- Java Development Kit (JDK) 17

\- Apache Maven

\- Redis Server 7

\- Docker Desktop (if running Redis in Docker)



\## Setup and Execution



\### 1. Start Redis



If using the existing Docker container:



```powershell

docker start redis-server

```



Verify the Redis connection:



```powershell

docker exec -it redis-server redis-cli

```



Then execute:



```redis

PING

```



Expected response:



```text

PONG

```



\### 2. Compile the project



From the project root directory:



```powershell

mvn clean compile

```



\### 3. Run the application



```powershell

mvn exec:java "-Dexec.mainClass=com.bda.Main"

```



\## Application Menu



The application provides the following options:



```text

======================================

&#x20;    REDIS BOOK MANAGEMENT SYSTEM

======================================



\------------- MAIN MENU -------------

1\. Add a new book

2\. View all books

3\. Search for a book

4\. Update a book

5\. Delete a book

0\. Exit

\-------------------------------------

```



\## Project Structure



```text

BDA-Lab8-Redis-Book-Management/

│

├── .github/

├── docs/

├── screenshots/

├── src/

│   └── main/

│       ├── java/

│       │   └── com/bda/

│       │       ├── Main.java

│       │       ├── Book.java

│       │       ├── BookService.java

│       │       └── RedisConfig.java

│       └── resources/

│

├── .gitignore

├── pom.xml

└── README.md

```



\## Testing



The application has been tested with the following operations:



\- Adding a new book.

\- Displaying all stored books.

\- Searching for a book by ID.

\- Updating book information.

\- Deleting a book.

\- Verifying that a deleted book can no longer be retrieved.

\- Rejecting empty text input.

\- Rejecting duplicate book IDs.



The project successfully compiles and executes using Java 17, Maven, Redis, and Jedis.



\## Academic Context



\*\*Module:\*\* Advanced Databases (BDA)  

\*\*Project:\*\* Lab 8 – Redis Book Management  

\*\*Academic Year:\*\* 2026–2027  

\*\*Semester:\*\* S1



