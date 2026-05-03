package com.hotelbook.api;

import com.hotelbook.api.handlers.BookingHandler;
import com.hotelbook.api.handlers.RoomHandler;
import com.hotelbook.events.BookingEventBus;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class ApiGateway {
    private static final int PORT = 8081;
    private HttpServer server;
    private RoomHandler roomHandler;
    private BookingHandler bookingHandler;

    public ApiGateway() {
        this.roomHandler = new RoomHandler();
        this.bookingHandler = new BookingHandler();
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/rooms", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                addCORSHeaders(exchange);
                if ("OPTIONS".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(200, -1);
                    exchange.close();
                } else if ("GET".equals(exchange.getRequestMethod())) {
                    System.out.println("[ApiGateway] GET /rooms");
                    roomHandler.handleGetRooms(exchange);
                } else {
                    sendError(exchange, 405, "Method not allowed");
                }
            }
        });

        server.createContext("/bookings", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                addCORSHeaders(exchange);
                if ("OPTIONS".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(200, -1);
                    exchange.close();
                } else if ("POST".equals(exchange.getRequestMethod())) {
                    System.out.println("[ApiGateway] POST /bookings");
                    bookingHandler.handleCreateBooking(exchange);
                } else {
                    sendError(exchange, 405, "Method not allowed");
                }
            }
        });

        server.createContext("/bookings/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                addCORSHeaders(exchange);
                if ("OPTIONS".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(200, -1);
                    exchange.close();
                } else if ("GET".equals(exchange.getRequestMethod())) {
                    // Extract booking ID from path
                    String path = exchange.getRequestURI().getPath();
                    String[] parts = path.split("/");
                    try {
                        int bookingId = Integer.parseInt(parts[2]);
                        System.out.println("[ApiGateway] GET /bookings/" + bookingId);
                        bookingHandler.handleGetBooking(exchange, bookingId);
                    } catch (NumberFormatException | IndexOutOfBoundsException e) {
                        sendError(exchange, 400, "Invalid booking ID");
                    }
                } else {
                    sendError(exchange, 405, "Method not allowed");
                }
            }
        });

        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                addCORSHeaders(exchange);
                if ("OPTIONS".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(200, -1);
                    exchange.close();
                } else {
                    System.out.println(
                            "[ApiGateway] Request: " + exchange.getRequestMethod() + " " + exchange.getRequestURI());
                    String response = getWelcomeMessage();
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, response.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes());
                    os.close();
                }
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("\n========================================");
        System.out.println("[ApiGateway] HTTP Server started on port " + PORT);
        System.out.println("========================================");
        System.out.println("Endpoints:");
        System.out.println("  GET  /rooms          - List available rooms");
        System.out.println("  POST /bookings       - Create a booking");
        System.out.println("  GET  /bookings/{id}  - Get booking details");
        System.out.println("========================================\n");
    }

    private void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        String response = "{\"error\":\"" + message + "\"}";
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        addCORSHeaders(exchange);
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

    private String getWelcomeMessage() {
        return "{\"message\":\"Welcome to Hotel Booking API\",\"version\":\"1.0\",\"endpoints\":{" +
                "\"rooms\":\"GET /rooms\"," +
                "\"createBooking\":\"POST /bookings\"," +
                "\"getBooking\":\"GET /bookings/{id}\"" +
                "}}";
    }

    public static void main(String[] args) {
        try {
            // Initialize database (Singleton)
            com.hotelbook.db.DatabaseConnection.getInstance();

            // Seed sample data (Singleton)
            com.hotelbook.db.DataSeeder.getInstance().seed();

            // Initialize event system (Singleton)
            BookingEventBus eventBus = BookingEventBus.getInstance();

            // Subscribe notification listener to events (Observer pattern)
            eventBus.subscribe(new NotificationListener());

            ApiGateway gateway = new ApiGateway();
            gateway.start();

            Thread.currentThread().join();
        } catch (IOException e) {
            System.err.println("[ApiGateway] Failed to start server: " + e.getMessage());
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.err.println("[ApiGateway] Server interrupted: " + e.getMessage());
        }
    }
}
