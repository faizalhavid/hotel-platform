package com.hotelbook.models;

public class Booking {
    private int id;
    private int roomId;
    private int customerId;
    private String status;
    private double totalPrice;
    private String createdAt;

    public Booking(int id, int roomId, int customerId, String status, double totalPrice, String createdAt) {
        this.id = id;
        this.roomId = roomId;
        this.customerId = customerId;
        this.status = status;
        this.totalPrice = totalPrice;
        this.createdAt = createdAt;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getRoomId() {
        return roomId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", roomId=" + roomId +
                ", customerId=" + customerId +
                ", status='" + status + '\'' +
                ", totalPrice=" + totalPrice +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}
