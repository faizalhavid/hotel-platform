package com.hotelbook.db;

import com.hotelbook.models.Payment;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PaymentRepository {
    private Connection connection;

    public PaymentRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public Payment save(int bookingId, double amount, String paymentMethod, String status) {
        try {
            Statement stmt = connection.createStatement();
            String createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
            String sql = "INSERT INTO payments (booking_id, amount, payment_method, status, created_at) " +
                    "VALUES (" + bookingId + ", " + amount + ", '" + paymentMethod + "', '" + status + "', '"
                    + createdAt + "')";
            stmt.execute(sql, Statement.RETURN_GENERATED_KEYS);

            ResultSet generatedKeys = stmt.getGeneratedKeys();
            int paymentId = 0;
            if (generatedKeys.next()) {
                paymentId = generatedKeys.getInt(1);
            }
            generatedKeys.close();
            stmt.close();

            return findById(paymentId);
        } catch (SQLException e) {
            System.err.println("[PaymentRepository] Error saving payment: " + e.getMessage());
        }
        return null;
    }

    public Payment findById(int id) {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM payments WHERE id = " + id);

            if (rs.next()) {
                Payment payment = new Payment(
                        rs.getInt("id"),
                        rs.getInt("booking_id"),
                        rs.getDouble("amount"),
                        rs.getString("payment_method"),
                        rs.getString("status"),
                        rs.getString("created_at"));
                rs.close();
                stmt.close();
                return payment;
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[PaymentRepository] Error fetching payment: " + e.getMessage());
        }
        return null;
    }
}
