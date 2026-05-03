package com.hotelbook.events;

import java.util.ArrayList;
import java.util.List;

public class BookingEventBus {
    private static BookingEventBus instance;
    private List<BookingEventListener> listeners;

    private BookingEventBus() {
        this.listeners = new ArrayList<>();
    }

    public static synchronized BookingEventBus getInstance() {
        if (instance == null) {
            instance = new BookingEventBus();
        }
        return instance;
    }

    public void subscribe(BookingEventListener listener) {
        listeners.add(listener);
        System.out.println("[EventBus] Listener subscribed. Total listeners: " + listeners.size());
    }

    public void unsubscribe(BookingEventListener listener) {
        listeners.remove(listener);
        System.out.println("[EventBus] Listener unsubscribed. Total listeners: " + listeners.size());
    }

    public void publish(BookingEvent event) {
        System.out.println("[EventBus] Publishing event: " + event.getEventType());
        for (BookingEventListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (Exception e) {
                System.err.println("[EventBus] Error notifying listener: " + e.getMessage());
            }
        }
    }
}
