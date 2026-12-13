package edu.najah.hotelhub.notification;

import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.BookingStatus;
import edu.najah.hotelhub.model.Guest;

import java.time.LocalDate;

/** Immutable notification payload; listeners never need the Booking itself. */
public record BookingEvent(BookingEventType type, String bookingId, Guest guest, String roomNumber,
                           BookingStatus status, String detail, LocalDate date) {

    public static BookingEvent of(BookingEventType type, Booking booking, String detail, LocalDate date) {
        return new BookingEvent(type, booking.id(), booking.guest(), booking.room().number(),
                booking.status(), detail, date);
    }

    public String summary() {
        return "Booking " + bookingId + " (room " + roomNumber + ") " + type.description()
                + " -> " + status + (detail == null || detail.isBlank() ? "" : " | " + detail);
    }
}
