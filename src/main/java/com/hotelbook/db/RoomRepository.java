package com.hotelbook.db;

import com.hotelbook.models.Room;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RoomRepository {
    private Connection connection;

    public RoomRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<Room> findAll() {
        List<Room> rooms = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM rooms");

            while (rs.next()) {
                Room room = new Room(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getDouble("price"),
                        rs.getBoolean("available"));
                rooms.add(room);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[RoomRepository] Error fetching rooms: " + e.getMessage());
        }
        return rooms;
    }

    public List<Room> findAvailable() {
        List<Room> rooms = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM rooms WHERE available = 1");

            while (rs.next()) {
                Room room = new Room(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getDouble("price"),
                        rs.getBoolean("available"));
                rooms.add(room);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[RoomRepository] Error fetching available rooms: " + e.getMessage());
        }
        return rooms;
    }

    public Room findById(int id) {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM rooms WHERE id = " + id);

            if (rs.next()) {
                Room room = new Room(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getDouble("price"),
                        rs.getBoolean("available"));
                rs.close();
                stmt.close();
                return room;
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[RoomRepository] Error fetching room: " + e.getMessage());
        }
        return null;
    }

    public void updateAvailability(int roomId, boolean available) {
        try {
            Statement stmt = connection.createStatement();
            String sql = "UPDATE rooms SET available = " + (available ? 1 : 0) + " WHERE id = " + roomId;
            stmt.execute(sql);
            stmt.close();
            System.out.println("[RoomRepository] Room " + roomId + " availability updated to " + available);
        } catch (SQLException e) {
            System.err.println("[RoomRepository] Error updating room: " + e.getMessage());
        }
    }
}
