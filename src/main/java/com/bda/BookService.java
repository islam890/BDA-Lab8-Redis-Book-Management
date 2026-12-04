package com.bda;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.Transaction;
import redis.clients.jedis.ScanParams;
import redis.clients.jedis.ScanResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Comparator;

public class BookService {

    private static final String BOOK_KEY_PREFIX = "book:";

    private static final String TITLE_INDEX_PREFIX = "idx:title:";
    private static final String AUTHOR_INDEX_PREFIX = "idx:author:";
    private static final String CATEGORY_INDEX_PREFIX = "idx:category:";

    private static final String YEAR_INDEX_KEY = "idx:year";

    // Normalize text before indexing or searching
    private String normalize(String value) {

        return value.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    // Generate secondary index keys
    private String titleIndexKey(String title) {
        return TITLE_INDEX_PREFIX + normalize(title);
    }

    private String authorIndexKey(String author) {
        return AUTHOR_INDEX_PREFIX + normalize(author);
    }

    private String categoryIndexKey(String category) {
        return CATEGORY_INDEX_PREFIX + normalize(category);
    }

    // Convert a Book object into a Redis Hash
    private Map<String, String> toBookMap(Book book) {

        Map<String, String> data = new HashMap<>();

        data.put("id", book.getId());
        data.put("title", book.getTitle());
        data.put("author", book.getAuthor());
        data.put("category", book.getCategory());
        data.put(
                "publicationYear",
                String.valueOf(book.getPublicationYear())
        );

        return data;
    }

    // Convert Redis Hash data into a Book object
    private Book toBook(Map<String, String> data) {

        if (data == null || data.isEmpty()) {
            return null;
        }

        return new Book(
                data.get("id"),
                data.get("title"),
                data.get("author"),
                data.get("category"),
                Integer.parseInt(data.get("publicationYear"))
        );
    }

    // Retrieve one book internally by ID
    private Book findBook(Jedis jedis, String id) {

        Map<String, String> data =
                jedis.hgetAll(BOOK_KEY_PREFIX + id);

        return toBook(data);
    }

    // Add a new book and update all indexes atomically
    public void addBook(Book book) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            String bookKey = BOOK_KEY_PREFIX + book.getId();

            // Watch the book key to prevent concurrent duplicate IDs
            jedis.watch(bookKey);

            if (jedis.exists(bookKey)) {

                jedis.unwatch();

                System.out.println(
                        "A book with this ID already exists."
                );

                return;
            }

            Transaction transaction = jedis.multi();

            // Store the book as a Redis Hash
            transaction.hmset(
                    bookKey,
                    toBookMap(book)
            );

            // Create secondary indexes
            transaction.sadd(
                    titleIndexKey(book.getTitle()),
                    book.getId()
            );

            transaction.sadd(
                    authorIndexKey(book.getAuthor()),
                    book.getId()
            );

            transaction.sadd(
                    categoryIndexKey(book.getCategory()),
                    book.getId()
            );

            // Add publication year to Sorted Set
            transaction.zadd(
                    YEAR_INDEX_KEY,
                    book.getPublicationYear(),
                    book.getId()
            );

            List<Object> result = transaction.exec();

            if (result == null) {

                System.out.println(
                        "Book addition cancelled due to a concurrent modification. Please retry."
                );

                return;
            }

            System.out.println("Book added successfully.");

        } catch (Exception e) {

            System.err.println(
                    "Error adding book: " + e.getMessage()
            );
        }
    }

    // Retrieve a book by ID
    public Book getBook(String id) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            return findBook(jedis, id);

        } catch (Exception e) {

            System.err.println(
                    "Error retrieving book: " + e.getMessage()
            );

            return null;
        }
    }

    // Retrieve all books using Redis SCAN
    private List<Book> scanAllBooks(Jedis jedis) {

        List<Book> books = new ArrayList<>();

        String cursor = ScanParams.SCAN_POINTER_START;

        ScanParams params = new ScanParams()
                .match(BOOK_KEY_PREFIX + "*")
                .count(100);

        // SCAN may return the same key more than once
        Set<String> processedKeys = new HashSet<>();

        do {

            ScanResult<String> scanResult =
                    jedis.scan(cursor, params);

            for (String key : scanResult.getResult()) {

                if (!processedKeys.add(key)) {
                    continue;
                }

                Map<String, String> data =
                        jedis.hgetAll(key);

                Book book = toBook(data);

                if (book != null) {
                    books.add(book);
                }
            }

            cursor = scanResult.getCursor();

        } while (!cursor.equals(ScanParams.SCAN_POINTER_START));

        // Keep the display order consistent
        books.sort(Comparator.comparing(Book::getId));

        return books;
    }

    // Display all books
    public void getAllBooks() {

        try (Jedis jedis = RedisConfig.getConnection()) {

            List<Book> books = scanAllBooks(jedis);

            if (books.isEmpty()) {
                System.out.println("No books found in Redis.");
                return;
            }

            for (Book book : books) {
                System.out.println(book);
            }

        } catch (Exception e) {

            System.err.println(
                    "Error retrieving books: " + e.getMessage()
            );
        }
    }

    // Display library statistics and analytics
    public void displayStatistics() {

        try (Jedis jedis = RedisConfig.getConnection()) {

            // Retrieve the actual book records from Redis Hashes
            List<Book> books = scanAllBooks(jedis);

            System.out.println("\n======================================");
            System.out.println("       LIBRARY STATISTICS");
            System.out.println("======================================");

            if (books.isEmpty()) {

                System.out.println("No books available.");
                System.out.println(
                        "Add books to generate statistics."
                );

                System.out.println("======================================");
                return;
            }

            int totalBooks = books.size();

            Map<String, Integer> categoryCounts =
                    new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

            Map<String, Integer> authorCounts =
                    new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

            int oldestYear = Integer.MAX_VALUE;
            int newestYear = Integer.MIN_VALUE;
            long totalYears = 0;

            // Aggregate statistics from book records
            for (Book book : books) {

                categoryCounts.merge(
                        book.getCategory(),
                        1,
                        Integer::sum
                );

                authorCounts.merge(
                        book.getAuthor(),
                        1,
                        Integer::sum
                );

                int year = book.getPublicationYear();

                oldestYear = Math.min(oldestYear, year);
                newestYear = Math.max(newestYear, year);

                totalYears += year;
            }

            double averageYear =
                    (double) totalYears / totalBooks;

            // Find the most represented category
            String mostRepresentedCategory = null;
            int highestCategoryCount = 0;

            for (Map.Entry<String, Integer> entry
                    : categoryCounts.entrySet()) {

                if (entry.getValue() > highestCategoryCount) {

                    mostRepresentedCategory = entry.getKey();
                    highestCategoryCount = entry.getValue();
                }
            }

            // General statistics
            System.out.println("\n--- GENERAL OVERVIEW ---");
            System.out.println("Total books: " + totalBooks);
            System.out.println(
                    "Number of categories: " + categoryCounts.size()
            );
            System.out.println(
                    "Number of authors: " + authorCounts.size()
            );

            // Category distribution
            System.out.println("\n--- BOOKS BY CATEGORY ---");

            for (Map.Entry<String, Integer> entry
                    : categoryCounts.entrySet()) {

                System.out.println(
                        entry.getKey() + ": " + entry.getValue()
                                + " book(s)"
                );
            }

            // Author distribution
            System.out.println("\n--- BOOKS BY AUTHOR ---");

            for (Map.Entry<String, Integer> entry
                    : authorCounts.entrySet()) {

                System.out.println(
                        entry.getKey() + ": " + entry.getValue()
                                + " book(s)"
                );
            }

            // Publication year statistics
            System.out.println("\n--- PUBLICATION YEAR STATISTICS ---");

            System.out.println("Oldest publication year: " + oldestYear);
            System.out.println("Newest publication year: " + newestYear);

            System.out.printf(
                    Locale.ROOT,
                    "Average publication year: %.2f%n",
                    averageYear
            );

            // Most represented category
            System.out.println("\n--- CATEGORY ANALYSIS ---");

            System.out.println(
                    "Most represented category: "
                            + mostRepresentedCategory
                            + " (" + highestCategoryCount + " book(s))"
            );

            System.out.println("\n======================================");

        } catch (Exception e) {

            System.err.println(
                    "Error generating statistics: " + e.getMessage()
            );
        }
    }

    // Update an existing book and maintain all indexes atomically
    public void updateBook(Book updatedBook) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            String bookKey =
                    BOOK_KEY_PREFIX + updatedBook.getId();

            // Watch the book Hash against concurrent modifications
            jedis.watch(bookKey);

            Book oldBook = findBook(
                    jedis,
                    updatedBook.getId()
            );

            if (oldBook == null) {

                jedis.unwatch();

                System.out.println("Book not found.");

                return;
            }

            Transaction transaction = jedis.multi();

            // Remove old secondary index memberships
            transaction.srem(
                    titleIndexKey(oldBook.getTitle()),
                    oldBook.getId()
            );

            transaction.srem(
                    authorIndexKey(oldBook.getAuthor()),
                    oldBook.getId()
            );

            transaction.srem(
                    categoryIndexKey(oldBook.getCategory()),
                    oldBook.getId()
            );

            // Update the book Hash
            transaction.hmset(
                    bookKey,
                    toBookMap(updatedBook)
            );

            // Add the updated secondary index memberships
            transaction.sadd(
                    titleIndexKey(updatedBook.getTitle()),
                    updatedBook.getId()
            );

            transaction.sadd(
                    authorIndexKey(updatedBook.getAuthor()),
                    updatedBook.getId()
            );

            transaction.sadd(
                    categoryIndexKey(updatedBook.getCategory()),
                    updatedBook.getId()
            );

            // Update publication year index
            transaction.zadd(
                    YEAR_INDEX_KEY,
                    updatedBook.getPublicationYear(),
                    updatedBook.getId()
            );

            List<Object> result = transaction.exec();

            if (result == null) {

                System.out.println(
                        "Book update cancelled due to a concurrent modification. Please retry."
                );

                return;
            }

            System.out.println("Book updated successfully.");

        } catch (Exception e) {

            System.err.println(
                    "Error updating book: " + e.getMessage()
            );
        }
    }

    // Delete a book and remove it from all indexes atomically
    public void deleteBook(String id) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            String bookKey = BOOK_KEY_PREFIX + id;

            // Watch the book Hash against concurrent modifications
            jedis.watch(bookKey);

            Book book = findBook(jedis, id);

            if (book == null) {

                jedis.unwatch();

                System.out.println("Book not found.");

                return;
            }

            Transaction transaction = jedis.multi();

            // Delete the main book Hash
            transaction.del(bookKey);

            // Remove the book from secondary indexes
            transaction.srem(
                    titleIndexKey(book.getTitle()),
                    id
            );

            transaction.srem(
                    authorIndexKey(book.getAuthor()),
                    id
            );

            transaction.srem(
                    categoryIndexKey(book.getCategory()),
                    id
            );

            // Remove the book from the publication year Sorted Set
            transaction.zrem(
                    YEAR_INDEX_KEY,
                    id
            );

            List<Object> result = transaction.exec();

            if (result == null) {

                System.out.println(
                        "Book deletion cancelled due to a concurrent modification. Please retry."
                );

                return;
            }

            System.out.println("Book deleted successfully.");

        } catch (Exception e) {

            System.err.println(
                    "Error deleting book: " + e.getMessage()
            );
        }
    }

    // Retrieve Book objects from a collection of IDs
    private List<Book> getBooksByIds(
            Jedis jedis,
            Set<String> ids
    ) {

        List<Book> books = new ArrayList<>();

        for (String id : ids) {

            Book book = findBook(jedis, id);

            if (book != null) {
                books.add(book);
            }
        }

        return books;
    }

    // Search by exact normalized title
    public List<Book> findByTitle(String title) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            Set<String> ids =
                    jedis.smembers(titleIndexKey(title));

            return getBooksByIds(jedis, ids);

        } catch (Exception e) {

            System.err.println(
                    "Error searching by title: " + e.getMessage()
            );

            return new ArrayList<>();
        }
    }

    // Search by exact normalized author
    public List<Book> findByAuthor(String author) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            Set<String> ids =
                    jedis.smembers(authorIndexKey(author));

            return getBooksByIds(jedis, ids);

        } catch (Exception e) {

            System.err.println(
                    "Error searching by author: " + e.getMessage()
            );

            return new ArrayList<>();
        }
    }

    // Search by exact normalized category
    public List<Book> findByCategory(String category) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            Set<String> ids =
                    jedis.smembers(categoryIndexKey(category));

            return getBooksByIds(jedis, ids);

        } catch (Exception e) {

            System.err.println(
                    "Error searching by category: " + e.getMessage()
            );

            return new ArrayList<>();
        }
    }

    // Search by publication year range
    public List<Book> findByYearRange(
            int minYear,
            int maxYear
    ) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            Set<String> ids = jedis.zrangeByScore(
                    YEAR_INDEX_KEY,
                    minYear,
                    maxYear
            );

            return getBooksByIds(jedis, ids);

        } catch (Exception e) {

            System.err.println(
                    "Error searching by year range: " + e.getMessage()
            );

            return new ArrayList<>();
        }
    }
}
