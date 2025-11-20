package com.example;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class BookDAO {

    private static final String url = "jdbc:mysql://localhost:3306/library_db";
    private static final String user = "root";
    private static final String password = "Vaishn@vi_21";

    // Connection
    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new SQLException("MySQL Driver not found");
        }
        return DriverManager.getConnection(url, user, password);
    }

    public boolean bookExistsByISBN(String isbn) {

        String sql = "SELECT id FROM books WHERE isbn = ?";

        try (Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                
            ps.setString(1, isbn);
            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {

            System.err.println("Error checking ISBN: " + e.getMessage());
            return false;
        }
    }

    public boolean addBook(String title, String author, String isbn, double price) {

        // Validation layer 1: Check duplicates

        if (bookExistsByISBN(isbn)) {
            System.err.println("❌ Book with ISBN " + isbn + " already exists in database!");
            return false;
        }
    
        // Validation layer 2: Database unique constraint

        String sql = "INSERT INTO books (title, author, isbn, price) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection(); 
            PreparedStatement ps = conn.prepareStatement(sql)) {
        
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, isbn);
            ps.setDouble(4, price);
        
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.err.println("❌ Database rejected duplicate ISBN: " + isbn);
            } else {
                System.err.println("Error adding book: " + e.getMessage());
            }
            return false;
        }  
    }

    public List<String> getAllBooks() {
        List<String> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY id";

        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String bookInfo = String.format("ID: %d | Title: %-20s | Author: %-15s | ISBN: %-13s | Price: $%.2f",
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("isbn"),
                    rs.getDouble("price"));
                books.add(bookInfo);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving books: " + e.getMessage());
        }
        return books;
    }
    
    public boolean updateBookPrice(int id, double newPrice) {
        String sql = "UPDATE books SET price = ? WHERE id = ?";

        try (Connection conn = getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, newPrice);
            ps.setInt(2, id);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating book price: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteBook(int id) {
        String sql = "DELETE FROM books WHERE id = ?";

        try (Connection conn = getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting book: " + e.getMessage());
            return false;
        }
    }
    
    // Additional utility method to check if book exists
    public boolean bookExists(int id) {
        String sql = "SELECT id FROM books WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();
            
        } catch (SQLException e) {
            System.err.println("Error checking book existence: " + e.getMessage());
            return false;
        }
    }
    
    // Additional method to get book by ID
    public String getBookById(int id) {
        String sql = "SELECT * FROM books WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return String.format("ID: %d | Title: %-20s | Author: %-15s | ISBN: %-13s | Price: $%.2f",
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("isbn"),
                    rs.getDouble("price"));
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving book: " + e.getMessage());
        }
        return "Book not found!";
    }
}