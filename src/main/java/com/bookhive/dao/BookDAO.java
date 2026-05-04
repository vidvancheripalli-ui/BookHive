package com.bookhive.dao;

import com.bookhive.model.Book;
import com.bookhive.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public boolean addBook(Book book) {
        String sql = "INSERT INTO books (title, author, description, condition_desc, price, seller_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getDescription());
            stmt.setString(4, book.getConditionDesc());
            stmt.setDouble(5, book.getPrice());
            stmt.setInt(6, book.getSellerId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT b.*, u.username, u.phone, u.email FROM books b JOIN users u ON b.seller_id = u.id ORDER BY b.created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setDescription(rs.getString("description"));
                book.setConditionDesc(rs.getString("condition_desc"));
                book.setPrice(rs.getDouble("price"));
                book.setSellerId(rs.getInt("seller_id"));
                book.setCreatedAt(rs.getTimestamp("created_at"));
                
                book.setSellerUsername(rs.getString("username"));
                book.setSellerPhone(rs.getString("phone"));
                book.setSellerEmail(rs.getString("email"));
                
                books.add(book);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return books;
    }
    
    public List<Book> searchBooks(String keyword) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT b.*, u.username, u.phone, u.email FROM books b JOIN users u ON b.seller_id = u.id " +
                     "WHERE b.title LIKE ? OR b.author LIKE ? ORDER BY b.created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book();
                    book.setId(rs.getInt("id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setDescription(rs.getString("description"));
                    book.setConditionDesc(rs.getString("condition_desc"));
                    book.setPrice(rs.getDouble("price"));
                    book.setSellerId(rs.getInt("seller_id"));
                    book.setCreatedAt(rs.getTimestamp("created_at"));
                    
                    book.setSellerUsername(rs.getString("username"));
                    book.setSellerPhone(rs.getString("phone"));
                    book.setSellerEmail(rs.getString("email"));
                    
                    books.add(book);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return books;
    }
}
