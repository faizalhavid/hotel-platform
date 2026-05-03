package com.hotelbook.api.handlers;

import com.hotelbook.db.RoomRepository;
import com.hotelbook.models.Room;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public class RoomHandler {
    private RoomRepository roomRepository;

    public RoomHandler() {
        this.roomRepository = new RoomRepository();
    }

    public void handleGetRooms(HttpExchange exchange) throws IOException {
        List<Room> rooms = roomRepository.findAvailable();
        String response = buildRoomResponse(rooms);

        addCORSHeaders(exchange);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private String buildRoomResponse(List<Room> rooms) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"rooms\":[");

        for (int i = 0; i < rooms.size(); i++) {
            Room room = rooms.get(i);
            sb.append("{");
            sb.append("\"id\":").append(room.getId()).append(",");
            sb.append("\"name\":\"").append(room.getName()).append("\",");
            sb.append("\"type\":\"").append(room.getType()).append("\",");
            sb.append("\"price\":").append(room.getPrice()).append(",");
            sb.append("\"available\":").append(room.isAvailable());
            sb.append("}");

            if (i < rooms.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]}");
        return sb.toString();
    }

    private void addCORSHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        exchange.getResponseHeaders().set("Access-Control-Max-Age", "3600");
    }
}
