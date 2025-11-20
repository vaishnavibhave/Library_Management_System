package com.example;

import java.util.List;
import java.util.Scanner;

public class Library_App {

    public static void main(String[] args) {
        // Display startup message
        System.out.println("=== Library Management System Starting ===");
        System.out.println("Database URL: jdbc:mysql://localhost:3306/library_db");
        
        BookDAO dao = new BookDAO();
        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== Library Management System ===");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Update Book Price");
            System.out.println("4. Delete Book");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            
            // Enhanced input validation
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
            } else {
                System.out.println("Invalid input! Please enter a number between 1-5.");
                scanner.nextLine(); // Clear invalid input
                choice = 0;
                continue;
            }

            switch (choice) {
                case 1:
                    addBookMenu(dao, scanner);
                    break;
                case 2:
                    viewAllBooks(dao);
                    break;
                case 3:
                    updateBookPriceMenu(dao, scanner);
                    break;
                case 4:
                    deleteBookMenu(dao, scanner);
                    break;
                case 5:
                    System.out.println("Thank you for using Library Management System!");
                    break;
                default:
                    System.out.println("Invalid choice! Please enter a number between 1-5.");
            }
        } while (choice != 5);

        scanner.close();
        System.out.println("Application closed successfully.");
    }

    private static void addBookMenu(BookDAO dao, Scanner scanner) {
        System.out.println("\n=== Add New Book ===");
        System.out.print("Enter book title: ");
        String title = scanner.nextLine();
        
        System.out.print("Enter author: ");
        String author = scanner.nextLine();
        
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine();
        
        System.out.print("Enter price: ");
        if (scanner.hasNextDouble()) {
            double price = scanner.nextDouble();
            scanner.nextLine(); // Consume newline

            boolean success = dao.addBook(title, author, isbn, price);
            if (success) {
                System.out.println("✓ Book added successfully!");
            } else {
                System.out.println("✗ Failed to add book! Please check database connection.");
            }
        } else {
            System.out.println("Invalid price! Please enter a valid number.");
            scanner.nextLine(); // Clear invalid input
        }
    }

    private static void viewAllBooks(BookDAO dao) {
        System.out.println("\n=== All Books in Library ===");
        List<String> books = dao.getAllBooks();
        
        if (books.isEmpty()) {
            System.out.println("No books found in the library.");
        } else {
            System.out.println("Total books: " + books.size());
            System.out.println("-----------------------------------------------");
            for (String book : books) {
                System.out.println(book);
            }
            System.out.println("-----------------------------------------------");
        }
    }

    private static void updateBookPriceMenu(BookDAO dao, Scanner scanner) {
        System.out.println("\n=== Update Book Price ===");
        System.out.print("Enter book ID to update: ");
        
        if (scanner.hasNextInt()) {
            int bookId = scanner.nextInt();
            
            System.out.print("Enter new price: ");
            if (scanner.hasNextDouble()) {
                double newPrice = scanner.nextDouble();
                scanner.nextLine(); // Consume newline

                boolean success = dao.updateBookPrice(bookId, newPrice);
                if (success) {
                    System.out.println("✓ Book price updated successfully!");
                } else {
                    System.out.println("✗ Failed to update book price! Book ID might not exist.");
                }
            } else {
                System.out.println("Invalid price! Please enter a valid number.");
                scanner.nextLine(); // Clear invalid input
            }
        } else {
            System.out.println("Invalid book ID! Please enter a valid number.");
            scanner.nextLine(); // Clear invalid input
        }
    }

    private static void deleteBookMenu(BookDAO dao, Scanner scanner) {
        System.out.println("\n=== Delete Book ===");
        System.out.print("Enter book ID to delete: ");
        
        if (scanner.hasNextInt()) {
            int bookId = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            // Show the book being deleted
            String bookInfo = dao.getBookById(bookId);
            if (!bookInfo.equals("Book not found!")) {
                System.out.println("Book to delete: " + bookInfo);
                
                System.out.print("Are you sure you want to delete this book? (yes/no): ");
                String confirmation = scanner.nextLine().toLowerCase();
                
                if (confirmation.equals("yes") || confirmation.equals("y")) {
                    boolean success = dao.deleteBook(bookId);
                    if (success) {
                        System.out.println("✓ Book deleted successfully!");
                    } else {
                        System.out.println("✗ Failed to delete book!");
                    }
                } else {
                    System.out.println("Deletion cancelled.");
                }
            } else {
                System.out.println("✗ Book not found! Please check the book ID.");
            }
        } else {
            System.out.println("Invalid book ID! Please enter a valid number.");
            scanner.nextLine(); // Clear invalid input
        }
    }
}