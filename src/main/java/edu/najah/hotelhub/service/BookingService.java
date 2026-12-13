package edu.najah.hotelhub.service;

import edu.najah.hotelhub.exception.EntityNotFoundException;
import edu.najah.hotelhub.exception.PaymentDeclinedException;
import edu.najah.hotelhub.exception.RoomNotAvailableException;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.BookingSnapshot;
import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.model.Room;
import edu.najah.hotelhub.notification.BookingEvent;
import edu.najah.hotelhub.notification.BookingEventPublisher;
import edu.najah.hotelhub.notification.BookingEventType;
import edu.najah.hotelhub.payment.PaymentService;
import edu.najah.hotelhub.pricing.PriceQuoter;
import edu.najah.hotelhub.refund.RefundCalculator;
import edu.najah.hotelhub.repository.BookingRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Application service for the booking lifecycle. All collaborators are injected. */
public class BookingService {

    private final BookingRepository bookings;
    private final PriceQuoter priceQuoter;
    private final PaymentService payments;
    private final RefundCalculator refunds;
    private final BookingEventPublisher events;
    private final Clock clock;

    public BookingService(BookingRepository bookings, PriceQuoter priceQuoter, PaymentService payments,
                          RefundCalculator refunds, BookingEventPublisher events, Clock clock) {
        this.bookings = bookings;
        this.priceQuoter = priceQuoter;
        this.payments = payments;
        this.refunds = refunds;
        this.events = events;
        this.clock = clock;
    }

    public Booking create(Booking.Builder request) {
        DateRange stay = request.stay();
        Room room = request.room();
        if (room != null) {
            room.ensureBookable();
            ensureNoConflict(room, stay, null);
        }
        Booking booking = request.id(bookings.nextId()).bookedOn(today()).pricedBy(priceQuoter).build();
        bookings.save(booking);
        publish(BookingEventType.CREATED, booking, "total " + booking.total() + " (" + booking.quote().policyName() + ")");
        return booking;
    }

    public Booking pay(String bookingId) {
        Booking booking = find(bookingId);
        try {
            booking.pay(() -> payments.charge(booking));
        } catch (PaymentDeclinedException declined) {
            publish(BookingEventType.PAYMENT_DECLINED, booking, declined.getMessage());
            throw declined;
        }
        publish(BookingEventType.CONFIRMED, booking, "paid " + booking.total() + " via "
                + booking.payment().orElseThrow().provider());
        return booking;
    }

    public Booking checkIn(String bookingId) {
        Booking booking = find(bookingId);
        booking.checkIn(today());
        publish(BookingEventType.CHECKED_IN, booking, "");
        return booking;
    }

    public Booking checkOut(String bookingId) {
        Booking booking = find(bookingId);
        booking.checkOut();
        publish(BookingEventType.CHECKED_OUT, booking, "room " + booking.room().number() + " needs cleaning");
        return booking;
    }

    /** @return the refund paid back to the guest (0.00 if none) */
    public Money cancel(String bookingId) {
        Booking booking = find(bookingId);
        Money refund = booking.cancel(today(), refunds,
                amount -> payments.refund(booking.payment().orElseThrow(), amount));
        publish(BookingEventType.CANCELLED, booking, "refund " + refund);
        return refund;
    }

    public Booking markNoShow(String bookingId) {
        Booking booking = find(bookingId);
        booking.markNoShow(today());
        publish(BookingEventType.NO_SHOW, booking, "no refund");
        return booking;
    }

    // ------------------------------------------------------------ used by undo/redo commands

    public void withdraw(Booking booking) {
        bookings.remove(booking.id());
        publish(BookingEventType.CREATION_UNDONE, booking, "");
    }

    public void reinstate(Booking booking) {
        booking.room().ensureBookable();
        ensureNoConflict(booking.room(), booking.stay(), booking);
        bookings.save(booking);
        publish(BookingEventType.CREATED, booking, "re-created by redo");
    }

    public void revert(Booking booking, BookingSnapshot before, BookingEventType undoEvent) {
        booking.restore(before);
        publish(undoEvent, booking, "");
    }

    public void ensureRoomFreeFor(Booking booking) {
        ensureNoConflict(booking.room(), booking.stay(), booking);
    }

    // ------------------------------------------------------------ queries

    public Booking find(String id) {
        return bookings.findById(id).orElseThrow(() -> new EntityNotFoundException("Booking", id));
    }

    public List<Booking> all() {
        return bookings.findAll();
    }

    private void ensureNoConflict(Room room, DateRange stay, Booking self) {
        bookings.findByRoom(room.number()).stream()
                .filter(other -> other != self && other.conflictsWith(stay))
                .findFirst()
                .ifPresent(other -> {
                    throw new RoomNotAvailableException("Room not available: room " + room.number()
                            + " is already booked " + other.stay().checkIn() + " -> " + other.stay().checkOut()
                            + " (booking " + other.id() + ")");
                });
    }

    private void publish(BookingEventType type, Booking booking, String detail) {
        events.publish(BookingEvent.of(type, booking, detail, today()));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
