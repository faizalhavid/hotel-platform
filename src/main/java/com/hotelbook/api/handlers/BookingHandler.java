package com.hotelbook.api.handlers;

import com.hotelbook.booking.BookingService;
import com.hotelbook.models.Booking;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class BookingHandler {
    private BookingService bookingService;

    public BookingHandler() {
        this.bookingService = new BookingService();
    }

    public void handleCreateBooking(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }

        String body = readRequestBody(exchange);
        BookingRequest request = parseBookingRequest(body);

        if (request == null || request.roomId == 0 || request.customerId == 0) {
            sendError(exchange, 400, "Invalid request body");
            return;
        }

        Booking booking = bookingService.createBooking(
                request.roomId,
                request.customerId,
                request.paymentMethod != null ? request.paymentMethod : "credit_card");

        if (booking == null) {
            sendError(exchange, 400, "Failed to create booking");
            return;
        }

        String response = buildBookingResponse(booking, true);
        addCORSHeaders(exchange);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(201, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    public void handleGetBooking(HttpExchange exchange, int bookingId) throws IOException {
        Booking booking = bookingService.getBooking(bookingId);

        if (booking == null) {
            sendError(exchange, 404, "Booking not found");
            return;
        }

        String response = buildBookingResponse(booking, false);
        addCORSHeaders(exchange);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        StringBuilder sb = new StringBuilder();
        byte[] buffer = new byte[1024];
        int len;
        while ((len = is.read(buffer)) != -1) {
            sb.append(new String(buffer, 0, len));
        }
        is.close();
        return sb.toString();
    }

    private BookingRequest parseBookingRequest(String body) {
        try {
            BookingRequest request = new BookingRequest();

            if (body.contains("\"roomId\"")) {
                int roomIdStart = body.indexOf("\"roomId\":") + 9;
                int roomIdEnd = body.indexOf(",", roomIdStart);
                if (roomIdEnd == -1)
                    roomIdEnd = body.indexOf("}", roomIdStart);
                request.roomId = Integer.parseInt(body.substring(roomIdStart, roomIdEnd).trim());
            }

            if (body.contains("\"customerId\"")) {
                int custIdStart = body.indexOf("\"customerId\":") + 13;
                int custIdEnd = body.indexOf(",", custIdStart);
                if (custIdEnd == -1)
                    custIdEnd = body.indexOf("}", custIdStart);
                request.customerId = Integer.parseInt(body.substring(custIdStart, custIdEnd).trim());
            }

            if (body.contains("\"paymentMethod\"")) {
                int methodStart = body.indexOf("\"paymentMethod\":\"") + 17;
                int methodEnd = body.indexOf("\"", methodStart);
                request.paymentMethod = body.substring(methodStart, methodEnd);
            }

            return request;
        } catch (Exception e) {
            System.err.println("[BookingHandler] Error parsing request: " + e.getMessage());
            return null;
        }
    }

    private String buildBookingResponse(Booking booking, boolean isCreation) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(booking.getId()).append(",");
        sb.append("\"roomId\":").append(booking.getRoomId()).append(",");
        sb.append("\"customerId\":").append(booking.getCustomerId()).append(",");
        sb.append("\"status\":\"").append(booking.getStatus()).append("\",");
        sb.append("\"totalPrice\":").append(booking.getTotalPrice()).append(",");
        sb.append("\"createdAt\":\"").append(booking.getCreatedAt()).append("\"");
        if (isCreation) {
            sb.append(",\"message\":\"Booking created successfully\"");
        }
        sb.append("}");
        return sb.toString();
    }

    private void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        String response = "{\"error\":\"" + message + "\"}";
        addCORSHeaders(exchange);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private void addCORSHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        exchange.getResponseHeaders().set("Access-Control-Max-Age", "3600");
    }

    static class BookingRequest {
        int roomId;
        int customerId;
        String paymentMethod;
    }
}
