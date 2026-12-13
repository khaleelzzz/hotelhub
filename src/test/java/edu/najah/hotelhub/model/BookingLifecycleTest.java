package edu.najah.hotelhub.model;

import edu.najah.hotelhub.TestHotel;
import edu.najah.hotelhub.app.HotelHub;
import edu.najah.hotelhub.exception.CheckInNotAllowedException;
import edu.najah.hotelhub.exception.InvalidBookingException;
import edu.najah.hotelhub.exception.InvalidStateTransitionException;
import edu.najah.hotelhub.exception.NoShowNotAllowedException;
import edu.najah.hotelhub.exception.RoomNotAvailableException;
import edu.najah.hotelhub.exception.RoomNotReadyException;
import edu.najah.hotelhub.exception.RoomUnderMaintenanceException;
import org.junit.jupiter.api.Test;

import static edu.najah.hotelhub.TestHotel.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingLifecycleTest {

    private final HotelHub hub = TestHotel.create("payfast", d(2, 1));
    private final Guest guest = TestHotel.guest(hub, MembershipLevel.REGULAR);

    private Booking book(String room, int inDay, int outDay) {
        return hub.bookings().create(TestHotel.request(hub, guest, room, d(3, inDay), d(3, outDay)));
    }

    @Test
    void builderRejectsMissingFieldsAndPastDates() {
        assertThrows(InvalidBookingException.class, () -> Booking.builder().build());
        assertThrows(InvalidBookingException.class,
                () -> hub.bookings().create(TestHotel.request(hub, guest, "101", d(1, 10), d(1, 12))));
    }

    @Test
    void overlappingBookingIsRejectedButBackToBackAccepted() {
        book("201", 10, 13);
        assertThrows(RoomNotAvailableException.class, () -> book("201", 12, 14));
        assertEquals(BookingStatus.PENDING, book("201", 13, 15).status());
    }

    @Test
    void cancelledBookingFreesTheRoom() {
        Booking first = book("201", 10, 13);
        hub.bookings().cancel(first.id());
        assertEquals(BookingStatus.PENDING, book("201", 10, 13).status());
    }

    @Test
    void maintenanceRoomCannotBeBooked() {
        assertThrows(RoomUnderMaintenanceException.class, () -> book("302", 10, 12));
    }

    @Test
    void pendingBookingCannotBeCheckedIn() {
        Booking b = book("101", 10, 13);
        hub.clock().setDate(d(3, 10));
        assertThrows(InvalidStateTransitionException.class, () -> hub.bookings().checkIn(b.id()));
    }

    @Test
    void checkInOnlyOnCheckInDate() {
        Booking b = book("101", 10, 13);
        hub.bookings().pay(b.id());
        hub.clock().setDate(d(3, 9));
        assertThrows(CheckInNotAllowedException.class, () -> hub.bookings().checkIn(b.id()));
        assertEquals(BookingStatus.CONFIRMED, b.status());
    }

    @Test
    void dirtyRoomCannotBeCheckedIntoUntilCleaned() {
        Booking first = book("101", 10, 13);
        Booking second = book("101", 13, 15);
        hub.bookings().pay(first.id());
        hub.bookings().pay(second.id());
        hub.clock().setDate(d(3, 10));
        hub.bookings().checkIn(first.id());
        hub.clock().setDate(d(3, 13));
        hub.bookings().checkOut(first.id());
        assertThrows(RoomNotReadyException.class, () -> hub.bookings().checkIn(second.id()));
        hub.housekeeping().markRoomCleaned("101");
        hub.bookings().checkIn(second.id());
        assertEquals(BookingStatus.CHECKED_IN, second.status());
    }

    @Test
    void noShowOnlyForConfirmedOnOrAfterCheckIn() {
        Booking b = book("101", 10, 13);
        assertThrows(InvalidStateTransitionException.class, () -> hub.bookings().markNoShow(b.id()));
        hub.bookings().pay(b.id());
        assertThrows(NoShowNotAllowedException.class, () -> hub.bookings().markNoShow(b.id()));
        hub.clock().setDate(d(3, 11));
        hub.bookings().markNoShow(b.id());
        assertEquals(BookingStatus.NO_SHOW, b.status());
        assertEquals(Money.ZERO, b.refundedAmount());
    }

    @Test
    void finalStatesRejectEverything() {
        Booking b = book("101", 10, 13);
        hub.bookings().cancel(b.id());
        assertThrows(InvalidStateTransitionException.class, () -> hub.bookings().pay(b.id()));
        assertThrows(InvalidStateTransitionException.class, () -> hub.bookings().cancel(b.id()));
    }
}
