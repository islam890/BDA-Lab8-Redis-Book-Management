package com.bda;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import redis.clients.jedis.Jedis;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookServiceTest {

    private BookService bookService;

    @BeforeEach
    void setUp() {

        // Ensure tests are running against isolated DB2.
        assertEquals(
                2,
                Integer.getInteger("redis.database", 1),
                "Tests must run against Redis DB2."
        );

        bookService = new BookService();

        // Clear only the test database before each test.
        try (Jedis jedis = RedisConfig.getConnection()) {
            jedis.flushDB();
        }
    }

    @AfterEach
    void tearDown() {

        // Clean up only DB2 after each test.
        try (Jedis jedis = RedisConfig.getConnection()) {
            jedis.flushDB();
        }
    }

    // Test 1: Add and retrieve a book.
    @Test
    void testAddAndRetrieveBook() {

        Book book = new Book(
                "T001",
                "Clean Code",
                "Robert C. Martin",
                "Software Engineering",
                2008
        );

        bookService.addBook(book);

        Book retrieved = bookService.getBook("T001");

        assertNotNull(retrieved);
        assertEquals("T001", retrieved.getId());
        assertEquals("Clean Code", retrieved.getTitle());
        assertEquals("Robert C. Martin", retrieved.getAuthor());
        assertEquals("Software Engineering", retrieved.getCategory());
        assertEquals(2008, retrieved.getPublicationYear());
    }

    // Test 2: Prevent duplicate book IDs.
    @Test
    void testDuplicateBookIdIsRejected() {

        Book original = new Book(
                "T002",
                "Clean Code",
                "Robert C. Martin",
                "Programming",
                2008
        );

        Book duplicate = new Book(
                "T002",
                "Different Book",
                "Different Author",
                "Data Science",
                2020
        );

        bookService.addBook(original);
        bookService.addBook(duplicate);

        Book retrieved = bookService.getBook("T002");

        assertNotNull(retrieved);
        assertEquals("Clean Code", retrieved.getTitle());
        assertEquals("Robert C. Martin", retrieved.getAuthor());
        assertEquals(2008, retrieved.getPublicationYear());
    }

    // Test 3: Update a book and maintain shared indexes.
    @Test
    void testUpdateBookMaintainsIndexes() {

        Book firstBook = new Book(
                "T003",
                "Java Basics",
                "John Smith",
                "Programming",
                2010
        );

        Book secondBook = new Book(
                "T004",
                "Advanced Java",
                "Jane Smith",
                "Programming",
                2015
        );

        bookService.addBook(firstBook);
        bookService.addBook(secondBook);

        Book updatedBook = new Book(
                "T003",
                "Java Advanced",
                "John Smith",
                "Data Science",
                2022
        );

        bookService.updateBook(updatedBook);

        // Verify the updated record.
        Book retrieved = bookService.getBook("T003");

        assertNotNull(retrieved);
        assertEquals("Java Advanced", retrieved.getTitle());
        assertEquals("Data Science", retrieved.getCategory());
        assertEquals(2022, retrieved.getPublicationYear());

        // Old title index must no longer contain T003.
        assertTrue(bookService.findByTitle("Java Basics").isEmpty());

        // New title index must contain T003.
        assertEquals(
                1,
                bookService.findByTitle("Java Advanced").size()
        );

        // Shared old category index must still contain T004.
        List<Book> programmingBooks =
                bookService.findByCategory("Programming");

        assertEquals(1, programmingBooks.size());
        assertEquals("T004", programmingBooks.get(0).getId());

        // New category index must contain T003.
        List<Book> dataScienceBooks =
                bookService.findByCategory("Data Science");

        assertEquals(1, dataScienceBooks.size());
        assertEquals("T003", dataScienceBooks.get(0).getId());

        // Verify publication year index was updated.
        assertTrue(bookService.findByYearRange(2010, 2015)
                .stream()
                .noneMatch(book -> book.getId().equals("T003")));

        assertEquals(
                1,
                bookService.findByYearRange(2022, 2022).size()
        );
    }

    // Test 4: Delete a book and remove its index memberships.
    @Test
    void testDeleteBookRemovesIndexes() {

        Book book = new Book(
                "T005",
                "Refactoring",
                "Martin Fowler",
                "Software Engineering",
                2018
        );

        bookService.addBook(book);

        bookService.deleteBook("T005");

        assertNull(bookService.getBook("T005"));

        assertTrue(bookService.findByTitle("Refactoring").isEmpty());
        assertTrue(bookService.findByAuthor("Martin Fowler").isEmpty());
        assertTrue(bookService.findByCategory("Software Engineering").isEmpty());
        assertTrue(bookService.findByYearRange(2018, 2018).isEmpty());
    }

    // Test 5: Search should normalize text.
    @Test
    void testSearchNormalizesText() {

        Book book = new Book(
                "T006",
                "Clean Code",
                "Robert C. Martin",
                "Software Engineering",
                2008
        );

        bookService.addBook(book);

        assertEquals(1, bookService.findByTitle("  CLEAN   CODE ").size());
        assertEquals(1, bookService.findByAuthor("ROBERT C. MARTIN").size());
        assertEquals(1, bookService.findByCategory(" software engineering ").size());
    }

    // Test 6: Search books within an inclusive year range.
    @Test
    void testFindByYearRange() {

        bookService.addBook(new Book(
                "T007", "Book A", "Author A", "Programming", 1999
        ));

        bookService.addBook(new Book(
                "T008", "Book B", "Author B", "Programming", 2008
        ));

        bookService.addBook(new Book(
                "T009", "Book C", "Author C", "Data Science", 2018
        ));

        List<Book> results = bookService.findByYearRange(2000, 2018);

        assertEquals(2, results.size());

        assertTrue(results.stream()
                .anyMatch(book -> book.getId().equals("T008")));

        assertTrue(results.stream()
                .anyMatch(book -> book.getId().equals("T009")));

        assertFalse(results.stream()
                .anyMatch(book -> book.getId().equals("T007")));
    }
}
