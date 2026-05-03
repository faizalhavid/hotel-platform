package com.hotelbook.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private static final String DB_URL = "jdbc:sqlite:hotel_booking.db";

    private DatabaseConnection() {
        try {
            this.connection = DriverManager.getConnection(DB_URL);
            System.out.println("[DB] Connected to SQLite database: " + DB_URL);
            initializeDatabase();
        } catch (SQLException e) {
            System.err.println("[DB] Connection error: " + e.getMessage());
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private void initializeDatabase() {
        try {
            Statement stmt = connection.createStatement();

            String createRoomsTable = "CREATE TABLE IF NOT EXISTS rooms (" +
                    "id INTEGER PRIMARY KEY," +
                    "name TEXT NOT NULL," +
                    "type TEXT NOT NULL," +
                    "price REAL NOT NULL," +
                    "available BOOLEAN NOT NULL)";
            stmt.execute(createRoomsTable);

            String createBookingsTable = "CREATE TABLE IF NOT EXISTS bookings (" +
                    "id INTEGER PRIMARY KEY," +
                    "room_id INTEGER NOT NULL," +
                    "customer_id INTEGER NOT NULL," +
                    "status TEXT NOT NULL," +
                    "total_price REAL NOT NULL," +
                    "created_at TEXT NOT NULL)";
            stmt.execute(createBookingsTable);

            String createPaymentsTable = "CREATE TABLE IF NOT EXISTS payments (" +
                    "id INTEGER PRIMARY KEY," +
                    "booking_id INTEGER NOT NULL," +
                    "amount REAL NOT NULL," +
                    "payment_method TEXT NOT NULL," +
                    "status TEXT NOT NULL," +
                    "created_at TEXT NOT NULL)";
            stmt.execute(createPaymentsTable);

            String createCustomersTable = "CREATE TABLE IF NOT EXISTS customers (" +
                    "id INTEGER PRIMARY KEY," +
                    "name TEXT NOT NULL," +
                    "email TEXT NOT NULL," +
                    "phone TEXT NOT NULL)";
            stmt.execute(createCustomersTable);

            stmt.close();
            System.out.println("[DB] Database tables initialized");
        } catch (SQLException e) {
            System.err.println("[DB] Error initializing database: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}
