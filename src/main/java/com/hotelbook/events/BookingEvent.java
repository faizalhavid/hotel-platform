package com.hotelbook.events;

public abstract class BookingEvent {
    private long timestamp;

    public BookingEvent() {
        this.timestamp = System.currentTimeMillis();
    }

    public long getTimestamp() {
        return timestamp;
    }

    public abstract String getEventType();
}
