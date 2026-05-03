package com.hotelbook.api;

import com.hotelbook.events.BookingCreatedEvent;
import com.hotelbook.events.BookingEvent;
import com.hotelbook.events.BookingEventListener;
import com.hotelbook.events.PaymentProcessedEvent;

public class NotificationListener implements BookingEventListener {

    @Override
    public void onEvent(BookingEvent event) {
        if (event instanceof BookingCreatedEvent) {
            handleBookingCreatedEvent((BookingCreatedEvent) event);
        } else if (event instanceof PaymentProcessedEvent) {
            handlePaymentProcessedEvent((PaymentProcessedEvent) event);
        }
    }

    private void handleBookingCreatedEvent(BookingCreatedEvent event) {
        System.out.println("\n[NotificationListener] NOTIFICATION: Booking created!");
        System.out.println("  - Booking ID: " + event.getBookingId());
        System.out.println("  - Customer ID: " + event.getCustomerId());
        System.out.println("  - Amount: $" + event.getAmount());
        System.out.println("  - Time: " + event.getTimestamp());
        System.out.println("  [Email would be sent to customer]");
    }

    private void handlePaymentProcessedEvent(PaymentProcessedEvent event) {
        System.out.println("\n[NotificationListener] NOTIFICATION: Payment processed!");
        System.out.println("  - Payment ID: " + event.getPaymentId());
        System.out.println("  - Booking ID: " + event.getBookingId());
        System.out.println("  - Amount: $" + event.getAmount());
        System.out.println("  - Status: " + event.getStatus());
        System.out.println("  [Confirmation email would be sent to customer]");
    }
}
