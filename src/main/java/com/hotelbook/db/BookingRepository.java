package com.hotelbook.db;

import com.hotelbook.models.Booking;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BookingRepository {
    private Connection connection;

    public BookingRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public Booking save(int roomId, int customerId, double totalPrice) {
        try {
            Statement stmt = connection.createStatement();
            String createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
            String sql = "INSERT INTO bookings (room_id, customer_id, status, total_price, created_at) " +
                    "VALUES (" + roomId + ", " + customerId + ", 'CONFIRMED', " + totalPrice + ", '" + createdAt + "')";
            stmt.execute(sql, Statement.RETURN_GENERATED_KEYS);

            ResultSet generatedKeys = stmt.getGeneratedKeys();
            int bookingId = 0;
            if (generatedKeys.next()) {
                bookingId = generatedKeys.getInt(1);
            }
            generatedKeys.close();
            stmt.close();

            return findById(bookingId);
        } catch (SQLException e) {
            System.err.println("[BookingRepository] Error saving booking: " + e.getMessage());
        }
        return null;
    }

    public Booking findById(int id) {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM bookings WHERE id = " + id);

            if (rs.next()) {
                Booking booking = new Booking(
                        rs.getInt("id"),
                        rs.getInt("room_id"),
                        rs.getInt("customer_id"),
                        rs.getString("status"),
                        rs.getDouble("total_price"),
                        rs.getString("created_at"));
                rs.close();
                stmt.close();
                return booking;
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[BookingRepository] Error fetching booking: " + e.getMessage());
        }
        return null;
    }

    public void updateStatus(int bookingId, String status) {
        try {
            Statement stmt = connection.createStatement();
            String sql = "UPDATE bookings SET status = '" + status + "' WHERE id = " + bookingId;
            stmt.execute(sql);
            stmt.close();
            System.out.println("[BookingRepository] Booking " + bookingId + " status updated to " + status);
        } catch (SQLException e) {
            System.err.println("[BookingRepository] Error updating booking: " + e.getMessage());
        }
    }
}
