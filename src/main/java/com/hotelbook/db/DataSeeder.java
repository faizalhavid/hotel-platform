package com.hotelbook.db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DataSeeder {
    private static DataSeeder instance;
    private Connection connection;
    private boolean seeded = false;

    private DataSeeder() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public static synchronized DataSeeder getInstance() {
        if (instance == null) {
            instance = new DataSeeder();
        }
        return instance;
    }

    public void seed() {
        if (seeded) {
            System.out.println("[DataSeeder] Database already seeded, skipping");
            return;
        }

        try {

            if (dataExists()) {
                System.out.println("[DataSeeder] Sample data already exists, skipping");
                seeded = true;
                return;
            }

            System.out.println("[DataSeeder] Starting data seeding...");
            seedRooms();
            seedCustomers();
            seeded = true;
            System.out.println("[DataSeeder] Data seeding completed successfully");
        } catch (SQLException e) {
            System.err.println("[DataSeeder] Error seeding data: " + e.getMessage());
        }
    }

    private boolean dataExists() throws SQLException {
        Statement stmt = connection.createStatement();
        ResultSet result = stmt.executeQuery("SELECT COUNT(*) FROM rooms");
        result.next();
        int count = result.getInt(1);
        result.close();
        stmt.close();
        return count > 0;
    }

    private void seedRooms() throws SQLException {
        Statement stmt = connection.createStatement();

        String[][] roomsData = {
                { "Room 101", "Single", "50.0" },
                { "Room 102", "Double", "75.0" },
                { "Room 103", "Suite", "150.0" },
                { "Room 104", "Single", "50.0" },
                { "Room 105", "Double", "75.0" },
                { "Room 106", "Suite", "150.0" }
        };

        for (String[] room : roomsData) {
            String sql = "INSERT INTO rooms (name, type, price, available) " +
                    "VALUES ('" + room[0] + "', '" + room[1] + "', " + room[2] + ", 1)";
            stmt.execute(sql);
        }

        stmt.close();
        System.out.println("[DataSeeder] ✓ Rooms data inserted (" + roomsData.length + " rooms)");
    }

    private void seedCustomers() throws SQLException {
        Statement stmt = connection.createStatement();

        String[][] customersData = {
                { "John Doe", "john@example.com", "1234567890" },
                { "Jane Smith", "jane@example.com", "0987654321" },
                { "Robert Johnson", "robert@example.com", "5555555555" },
                { "Emily Brown", "emily@example.com", "6666666666" },
                { "Michael Davis", "michael@example.com", "7777777777" }
        };

        for (String[] customer : customersData) {
            String sql = "INSERT INTO customers (name, email, phone) " +
                    "VALUES ('" + customer[0] + "', '" + customer[1] + "', '" + customer[2] + "')";
            stmt.execute(sql);
        }

        stmt.close();
        System.out.println("[DataSeeder] ✓ Customers data inserted (" + customersData.length + " customers)");
    }

    boolean isSeeded() {
        return seeded;
    }
}
