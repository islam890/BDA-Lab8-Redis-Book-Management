package com.bda;

import redis.clients.jedis.Jedis;
import java.util.HashMap;
import java.util.Map;

public class BookService {

    private static final String BOOK_KEY_PREFIX = "book:";

    // CREATE: Add a new book to Redis
    public void addBook(Book book) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            String key = BOOK_KEY_PREFIX + book.getId();

            if (jedis.exists(key)) {
                System.out.println("Error: A book with this ID already exists.");
                return;
            }

            Map<String, String> bookData = new HashMap<>();

            bookData.put("id", book.getId());
            bookData.put("title", book.getTitle());
            bookData.put("author", book.getAuthor());
            bookData.put("category", book.getCategory());
            bookData.put("publicationYear",
                    String.valueOf(book.getPublicationYear()));

            jedis.hset(key, bookData);

            System.out.println("Book added successfully!");
        }
    }

    // READ: Retrieve a book by ID
    public Book getBook(String id) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            String key = BOOK_KEY_PREFIX + id;

            Map<String, String> data = jedis.hgetAll(key);

            if (data.isEmpty()) {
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
    }

    // READ: Retrieve all books
    
    public void getAllBooks() {

        try (Jedis jedis = RedisConfig.getConnection()) {

            java.util.Set<String> keys =
                    jedis.keys(BOOK_KEY_PREFIX + "*");

            if (keys.isEmpty()) {
                System.out.println("No books found in Redis.");
                return;
            }

            for (String key : keys) {

                Map<String, String> data = jedis.hgetAll(key);

                Book book = new Book(
                        data.get("id"),
                        data.get("title"),
                        data.get("author"),
                        data.get("category"),
                        Integer.parseInt(data.get("publicationYear"))
                );

                System.out.println(book);
            }
        }
    }


    // UPDATE: Modify an existing book
    public void updateBook(Book book) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            String key = BOOK_KEY_PREFIX + book.getId();

            if (!jedis.exists(key)) {
                System.out.println("Error: Book not found.");
                return;
            }

            Map<String, String> bookData = new HashMap<>();

            bookData.put("title", book.getTitle());
            bookData.put("author", book.getAuthor());
            bookData.put("category", book.getCategory());
            bookData.put("publicationYear",
                    String.valueOf(book.getPublicationYear()));

            jedis.hset(key, bookData);

            System.out.println("Book updated successfully!");
        }
    }

    // DELETE: Remove a book by ID
    public void deleteBook(String id) {

        try (Jedis jedis = RedisConfig.getConnection()) {

            String key = BOOK_KEY_PREFIX + id;

            if (jedis.del(key) == 1) {
                System.out.println("Book deleted successfully!");
            } else {
                System.out.println("Error: Book not found.");
            }
        }
    }
}
