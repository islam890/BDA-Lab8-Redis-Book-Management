package com.bda;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final BookService bookService = new BookService();

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("     REDIS BOOK MANAGEMENT SYSTEM");
        System.out.println("======================================");

        while (true) {

            displayMenu();

            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    addBook();
                    break;

                case "2":
                    viewAllBooks();
                    break;

                case "3":
                    searchMenu();
                    break;

                case "4":
                    updateBook();
                    break;

                case "5":
                    deleteBook();
                    break;

                case "6":
                    displayStatistics();
                    break;

                case "0":
                    System.out.println("Thank you for using the system!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid option. Please try again.");
            }

            System.out.println();
        }
    }

    // Display the main menu
    private static void displayMenu() {

        System.out.println("\n------------- MAIN MENU -------------");
        System.out.println("1. Add a new book");
        System.out.println("2. View all books");
        System.out.println("3. Advanced Search");
        System.out.println("4. Update a book");
        System.out.println("5. Delete a book");
        System.out.println("6. Statistics & Analytics");
        System.out.println("0. Exit");
        System.out.println("-------------------------------------");
    }

    // CREATE
    private static void addBook() {

        System.out.println("\n--- ADD NEW BOOK ---");

        String id = readRequired("Book ID: ");
        String title = readRequired("Title: ");
        String author = readRequired("Author: ");
        String category = readRequired("Category: ");
        int year = readYear("Publication year: ");

        Book book = new Book(id, title, author, category, year);

        bookService.addBook(book);
    }

    // READ ALL
    private static void viewAllBooks() {

        System.out.println("\n--- ALL BOOKS ---");

        bookService.getAllBooks();
    }

    // ADVANCED SEARCH MENU
    private static void searchMenu() {

        while (true) {

            System.out.println("\n----------- SEARCH MENU -----------");
            System.out.println("1. Search by ID");
            System.out.println("2. Search by Title");
            System.out.println("3. Search by Author");
            System.out.println("4. Search by Category");
            System.out.println("5. Search by Publication Year Range");
            System.out.println("0. Back to Main Menu");
            System.out.println("-----------------------------------");

            System.out.print("Choose a search option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    searchById();
                    break;

                case "2":
                    searchByTitle();
                    break;

                case "3":
                    searchByAuthor();
                    break;

                case "4":
                    searchByCategory();
                    break;

                case "5":
                    searchByYearRange();
                    break;

                case "0":
                    return;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    // Search by ID
    private static void searchById() {

        System.out.println("\n--- SEARCH BY ID ---");

        String id = readRequired("Enter book ID: ");

        Book book = bookService.getBook(id);

        if (book != null) {
            System.out.println("Book found:");
            System.out.println(book);
        } else {
            System.out.println("Book not found.");
        }
    }

    // Search by title
    private static void searchByTitle() {

        System.out.println("\n--- SEARCH BY TITLE ---");

        String title = readRequired("Enter book title: ");

        List<Book> books = bookService.findByTitle(title);

        displaySearchResults(books);
    }

    // Search by author
    private static void searchByAuthor() {

        System.out.println("\n--- SEARCH BY AUTHOR ---");

        String author = readRequired("Enter author name: ");

        List<Book> books = bookService.findByAuthor(author);

        displaySearchResults(books);
    }

    // Search by category
    private static void searchByCategory() {

        System.out.println("\n--- SEARCH BY CATEGORY ---");

        String category = readRequired("Enter category: ");

        List<Book> books = bookService.findByCategory(category);

        displaySearchResults(books);
    }

    // Search by publication year range
    private static void searchByYearRange() {

        System.out.println("\n--- SEARCH BY YEAR RANGE ---");

        int minYear = readYear("Enter minimum publication year: ");
        int maxYear = readYear("Enter maximum publication year: ");

        if (minYear > maxYear) {
            System.out.println(
                    "Invalid range: minimum year cannot exceed maximum year."
            );
            return;
        }

        List<Book> books = bookService.findByYearRange(
                minYear,
                maxYear
        );

        displaySearchResults(books);
    }

    // Display search results
    private static void displaySearchResults(List<Book> books) {

        if (books == null || books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        System.out.println("\nSearch Results (" + books.size() + "):");

        for (Book book : books) {
            System.out.println(book);
        }
    }

    // UPDATE
    private static void updateBook() {

        System.out.println("\n--- UPDATE BOOK ---");

        String id = readRequired("Enter book ID to update: ");

        Book existingBook = bookService.getBook(id);

        if (existingBook == null) {
            System.out.println("Book not found.");
            return;
        }

        System.out.println("Current book:");
        System.out.println(existingBook);

        System.out.println("\nEnter the new information:");

        String title = readRequired("New title: ");
        String author = readRequired("New author: ");
        String category = readRequired("New category: ");
        int year = readYear("New publication year: ");

        Book updatedBook = new Book(
                id,
                title,
                author,
                category,
                year
        );

        bookService.updateBook(updatedBook);
    }

    // DELETE
    private static void deleteBook() {

        System.out.println("\n--- DELETE BOOK ---");

        String id = readRequired("Enter book ID to delete: ");

        bookService.deleteBook(id);
    }

    // STATISTICS & ANALYTICS
    private static void displayStatistics() {

        bookService.displayStatistics();
    }

    // Read non-empty text
    private static String readRequired(String message) {

        while (true) {

            System.out.print(message);

            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    // Read a valid positive integer year
    private static int readYear(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {

                int year = Integer.parseInt(input);

                if (year > 0) {
                    return year;
                }

                System.out.println("Year must be a positive number.");

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid year. Enter a valid number."
                );
            }
        }
    }
}
