package com.hotelbook.booking;

import com.hotelbook.models.Booking;
import com.hotelbook.models.Payment;
import com.hotelbook.models.Room;
import com.hotelbook.db.BookingRepository;
import com.hotelbook.db.PaymentRepository;
import com.hotelbook.db.RoomRepository;
import com.hotelbook.events.BookingCreatedEvent;
import com.hotelbook.events.BookingEventBus;
import com.hotelbook.events.PaymentProcessedEvent;
import com.hotelbook.factory.PaymentFactory;

public class BookingService {
    private BookingRepository bookingRepository;
    private RoomRepository roomRepository;
    private PaymentRepository paymentRepository;
    private BookingEventBus eventBus;

    public BookingService() {
        this.bookingRepository = new BookingRepository();
        this.roomRepository = new RoomRepository();
        this.paymentRepository = new PaymentRepository();
        this.eventBus = BookingEventBus.getInstance();
    }

    public Booking createBooking(int roomId, int customerId, String paymentMethod) {
        System.out.println("\n[BookingService] Creating booking for Room " + roomId + ", Customer " + customerId);

        Room room = roomRepository.findById(roomId);
        if (room == null || !room.isAvailable()) {
            System.err.println("[BookingService] Room " + roomId + " is not available");
            return null;
        }

        // Create booking
        Booking booking = bookingRepository.save(roomId, customerId, room.getPrice());
        if (booking == null) {
            System.err.println("[BookingService] Failed to create booking");
            return null;
        }

        System.out.println("[BookingService] Booking created: " + booking);
        roomRepository.updateAvailability(roomId, false);

        BookingCreatedEvent event = new BookingCreatedEvent(booking.getId(), customerId, room.getPrice());
        eventBus.publish(event);

        processPayment(booking.getId(), booking.getTotalPrice(), paymentMethod);

        return booking;
    }

    private void processPayment(int bookingId, double amount, String paymentMethod) {
        System.out.println("\n[BookingService] Processing payment for Booking " + bookingId);

        String method = PaymentFactory.createPaymentMethod(paymentMethod);

        boolean paymentSuccess = simulatePaymentProcessing(amount);

        String paymentStatus = paymentSuccess ? "SUCCESS" : "FAILED";
        Payment payment = paymentRepository.save(bookingId, amount, method, paymentStatus);

        if (payment != null) {
            System.out.println("[BookingService] Payment processed: " + payment);

            String bookingStatus = paymentSuccess ? "PAID" : "PAYMENT_FAILED";
            bookingRepository.updateStatus(bookingId, bookingStatus);

            PaymentProcessedEvent paymentEvent = new PaymentProcessedEvent(
                    payment.getId(),
                    bookingId,
                    amount,
                    paymentStatus);
            eventBus.publish(paymentEvent);
        }
    }

    // debug
    private boolean simulatePaymentProcessing(double amount) {
        System.out.println("[BookingService] Simulating payment processing for amount: $" + amount);
        return true;
    }

    public Booking getBooking(int bookingId) {
        return bookingRepository.findById(bookingId);
    }
}
