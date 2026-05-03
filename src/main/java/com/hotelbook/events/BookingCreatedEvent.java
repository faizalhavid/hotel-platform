package com.hotelbook.events;

public class BookingCreatedEvent extends BookingEvent {
    private int bookingId;
    private int customerId;
    private double amount;

    public BookingCreatedEvent(int bookingId, int customerId, double amount) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.amount = amount;
    }

    public int getBookingId() {
        return bookingId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String getEventType() {
        return "BOOKING_CREATED";
    }
}
