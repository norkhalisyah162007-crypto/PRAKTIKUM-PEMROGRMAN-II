package com.example.module07.dao.impl;

import com.example.module07.config.DatabaseConnection;
import com.example.module07.dao.SaleDao;
import com.example.module07.model.Sale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class SaleDaoImpl implements SaleDao {

    @Override
    public void addSale(Sale sale) {
        String query = "INSERT INTO sales (quantity, total_price, sale_date, customer_id, book_id) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, sale.getQuantity());
            pstmt.setDouble(2, sale.getTotalPrice());
            pstmt.setDate(3, new java.sql.Date(sale.getSaleDate().getTime()));
            pstmt.setInt(4, sale.getCustomerId());
            pstmt.setInt(5, sale.getBookId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ObservableList<Sale> findAllSales() {
        ObservableList<Sale> sales = FXCollections.observableArrayList();
        String query = "SELECT s.sale_id, s.quantity, s.total_price, s.sale_date, " +
                "s.customer_id, s.book_id, c.name AS customer_name, b.title AS book_title " +
                "FROM sales s " +
                "JOIN customers c ON s.customer_id = c.customer_id " +
                "JOIN books b ON s.book_id = b.book_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                sales.add(new Sale(
                        rs.getInt("sale_id"),
                        rs.getInt("quantity"),
                        rs.getDouble("total_price"),
                        rs.getDate("sale_date"),
                        rs.getInt("customer_id"),
                        rs.getInt("book_id"),
                        rs.getString("customer_name"),
                        rs.getString("book_title")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sales;
    }

    @Override
    public void updateSale(Sale sale) {
        String query = "UPDATE sales SET quantity = ?, total_price = ?, sale_date = ?, " +
                "customer_id = ?, book_id = ? WHERE sale_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, sale.getQuantity());
            pstmt.setDouble(2, sale.getTotalPrice());
            pstmt.setDate(3, new java.sql.Date(sale.getSaleDate().getTime()));
            pstmt.setInt(4, sale.getCustomerId());
            pstmt.setInt(5, sale.getBookId());
            pstmt.setInt(6, sale.getSaleId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteSale(int saleId) {
        String query = "DELETE FROM sales WHERE sale_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, saleId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}