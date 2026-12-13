package edu.najah.hotelhub.command;

import edu.najah.hotelhub.TestHotel;
import edu.najah.hotelhub.app.HotelHub;
import edu.najah.hotelhub.exception.NothingToUndoException;
import edu.najah.hotelhub.exception.UndoNotAllowedException;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.BookingStatus;
import edu.najah.hotelhub.model.MembershipLevel;
import edu.najah.hotelhub.model.RoomStatus;
import org.junit.jupiter.api.Test;

import static edu.najah.hotelhub.TestHotel.d;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandHistoryTest {

    private final HotelHub hub = TestHotel.create("payfast", d(2, 1));
    private final CommandHistory history = hub.commandHistory();

    private Booking create() {
        CreateBookingCommand command = new CreateBookingCommand(hub.bookings(),
                TestHotel.request(hub, TestHotel.guest(hub, MembershipLevel.REGULAR), "201", d(3, 10), d(3, 13)));
        history.execute(command);
        return command.booking();
    }

    @Test
    void undoAndRedoCreateBooking() {
        Booking b = create();
        history.undo();
        assertTrue(hub.bookings().all().isEmpty());
        history.redo();
        assertEquals(b, hub.bookings().find(b.id()));
    }

    @Test
    void multiLevelUndoOfCheckInAndCheckOut() {
        Booking b = create();
        hub.bookings().pay(b.id());
        hub.clock().setDate(d(3, 10));
        history.execute(new CheckInCommand(hub.bookings(), b.id()));
        history.execute(new CheckOutCommand(hub.bookings(), b.id()));
        history.undo();
        history.undo();
        assertEquals(BookingStatus.CONFIRMED, b.status());
        assertEquals(RoomStatus.AVAILABLE, b.room().status());
        history.redo();
        assertEquals(BookingStatus.CHECKED_IN, b.status());
        assertEquals(RoomStatus.OCCUPIED, b.room().status());
    }

    @Test
    void paidBookingCreationCannotBeUndone() {
        Booking b = create();
        hub.bookings().pay(b.id());
        assertThrows(UndoNotAllowedException.class, history::undo);
        assertEquals(BookingStatus.CONFIRMED, b.status());
    }

    @Test
    void cancellationWithoutRefundCanBeUndone() {
        Booking b = create();
        history.execute(new CancelBookingCommand(hub.bookings(), b.id()));
        history.undo();
        assertEquals(BookingStatus.PENDING, b.status());
    }

    @Test
    void refundedCancellationCannotBeUndone() {
        Booking b = create();
        hub.bookings().pay(b.id());
        hub.clock().setDate(d(3, 1));
        history.execute(new CancelBookingCommand(hub.bookings(), b.id()));
        assertThrows(UndoNotAllowedException.class, history::undo);
        assertEquals(BookingStatus.CANCELLED, b.status());
        assertTrue(hub.auditLog().entries().stream().anyMatch(e -> e.message().startsWith("UNDO REFUSED")));
    }

    @Test
    void emptyHistory() {
        assertThrows(NothingToUndoException.class, history::undo);
        assertThrows(NothingToUndoException.class, history::redo);
    }
}
