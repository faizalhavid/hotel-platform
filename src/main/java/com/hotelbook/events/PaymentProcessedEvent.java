package com.hotelbook.events;

public class PaymentProcessedEvent extends BookingEvent {
    private int paymentId;
    private int bookingId;
    private double amount;
    private String status;

    public PaymentProcessedEvent(int paymentId, int bookingId, double amount, String status) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.status = status;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String getEventType() {
        return "PAYMENT_PROCESSED";
    }
}
