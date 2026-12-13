package edu.najah.hotelhub.model;

import edu.najah.hotelhub.exception.CheckInNotAllowedException;
import edu.najah.hotelhub.exception.InvalidBookingException;
import edu.najah.hotelhub.exception.NoShowNotAllowedException;
import edu.najah.hotelhub.model.state.BookingState;
import edu.najah.hotelhub.model.state.PendingState;
import edu.najah.hotelhub.pricing.PriceQuoter;
import edu.najah.hotelhub.refund.RefundCalculator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A room booking. Its lifecycle is delegated to a {@link BookingState} object («State» context);
 * it is created only through {@link Builder} («Builder»).
 */
public class Booking {

    private final String id;
    private final Guest guest;
    private final Room room;
    private final DateRange stay;
    private final List<BookingExtra> extras;
    private final String specialRequests;
    private final LocalDate bookedOn;
    private final PriceQuote quote;

    private BookingState state = new PendingState();
    private PaymentReceipt payment;
    private Money refundedAmount = Money.ZERO;
    private RefundReceipt refund;
    private int version;

    private Booking(Builder b, DateRange stay, PriceQuote quote) {
        this.id = b.id;
        this.guest = b.guest;
        this.room = b.room;
        this.stay = stay;
        this.extras = List.copyOf(b.extras);
        this.specialRequests = b.specialRequests;
        this.bookedOn = b.bookedOn;
        this.quote = quote;
    }

    public static Builder builder() {
        return new Builder();
    }

    // ---------------------------------------------------------------- queries

    public String id() {
        return id;
    }

    public Guest guest() {
        return guest;
    }

    public Room room() {
        return room;
    }

    public DateRange stay() {
        return stay;
    }

    public List<BookingExtra> extras() {
        return extras;
    }

    public Optional<String> specialRequests() {
        return Optional.ofNullable(specialRequests);
    }

    public LocalDate bookedOn() {
        return bookedOn;
    }

    public PriceQuote quote() {
        return quote;
    }

    public Money total() {
        return quote.total();
    }

    public BookingStatus status() {
        return state.status();
    }

    public Optional<PaymentReceipt> payment() {
        return Optional.ofNullable(payment);
    }

    public Money refundedAmount() {
        return refundedAmount;
    }

    public Optional<RefundReceipt> refund() {
        return Optional.ofNullable(refund);
    }

    public int version() {
        return version;
    }

    /** True if this booking keeps the room busy for any night of {@code other}. */
    public boolean conflictsWith(DateRange other) {
        return state.blocksRoom() && stay.overlaps(other);
    }

    public boolean countsTowardRevenue() {
        return state.countsTowardRevenue();
    }

    // ---------------------------------------------------------------- lifecycle

    /** Charges the guest; on a decline the exception propagates and the booking stays PENDING. */
    public void pay(Supplier<PaymentReceipt> charge) {
        BookingState next = state.pay();
        payment = charge.get();
        moveTo(next);
    }

    public void checkIn(LocalDate today) {
        BookingState next = state.checkIn();
        if (!today.equals(stay.checkIn())) {
            throw new CheckInNotAllowedException("Check-in for booking " + id + " is only possible on "
                    + stay.checkIn() + " (today is " + today + ")");
        }
        room.occupy();
        moveTo(next);
    }

    public void checkOut() {
        BookingState next = state.checkOut();
        room.vacate();
        moveTo(next);
    }

    /**
     * Cancels the booking. The current state decides whether a refund is due; if one is, it is
     * paid back through {@code refundIssuer}.
     */
    public Money cancel(LocalDate today, RefundCalculator calculator,
                        Function<Money, RefundReceipt> refundIssuer) {
        BookingState next = state.cancel();
        Money due = state.refundDue(this, today, calculator);
        if (due.isPositive()) {
            refund = refundIssuer.apply(due);
        }
        refundedAmount = due;
        moveTo(next);
        return due;
    }

    public void markNoShow(LocalDate today) {
        BookingState next = state.markNoShow();
        if (today.isBefore(stay.checkIn())) {
            throw new NoShowNotAllowedException("Booking " + id + " can be marked NO_SHOW only on or after "
                    + stay.checkIn());
        }
        moveTo(next);
    }

    // ---------------------------------------------------------------- undo support (Memento)

    public BookingSnapshot snapshot() {
        return new BookingSnapshot(state, payment, refundedAmount, refund, room.status(), version);
    }

    public void restore(BookingSnapshot snapshot) {
        state = snapshot.state();
        payment = snapshot.payment();
        refundedAmount = snapshot.refundedAmount();
        refund = snapshot.refund();
        room.restoreStatus(snapshot.roomStatus());
        version = snapshot.version();   // a true restore: earlier commands can still be undone
    }

    private void moveTo(BookingState next) {
        state = next;
        version++;
    }

    @Override
    public String toString() {
        return String.format("%s  room %-4s %-6s  %s  %-28s %-11s total %8s%s", id, room.number(),
                room.typeName(), guest.name(), stay, status(), total(),
                refundedAmount.isPositive() ? "  refunded " + refundedAmount : "");
    }

    // ================================================================ Builder

    /** «Builder»: collects required fields and optional extras; build() validates them. */
    public static final class Builder {
        private String id;
        private Guest guest;
        private Room room;
        private LocalDate checkIn;
        private LocalDate checkOut;
        private final Set<BookingExtra> extras = new LinkedHashSet<>();
        private String specialRequests;
        private LocalDate bookedOn;
        private PriceQuoter quoter;

        private Builder() {
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder guest(Guest guest) {
            this.guest = guest;
            return this;
        }

        public Builder room(Room room) {
            this.room = room;
            return this;
        }

        public Builder checkIn(LocalDate checkIn) {
            this.checkIn = checkIn;
            return this;
        }

        public Builder checkOut(LocalDate checkOut) {
            this.checkOut = checkOut;
            return this;
        }

        public Builder withExtraBed() {
            return withExtra(BookingExtra.EXTRA_BED);
        }

        public Builder withAirportPickup() {
            return withExtra(BookingExtra.AIRPORT_PICKUP);
        }

        public Builder withLateCheckout() {
            return withExtra(BookingExtra.LATE_CHECKOUT);
        }

        public Builder withExtra(BookingExtra extra) {
            extras.add(extra);
            return this;
        }

        public Builder specialRequests(String text) {
            this.specialRequests = text == null || text.isBlank() ? null : text.trim();
            return this;
        }

        public Builder bookedOn(LocalDate today) {
            this.bookedOn = today;
            return this;
        }

        public Builder pricedBy(PriceQuoter quoter) {
            this.quoter = quoter;
            return this;
        }

        public Room room() {
            return room;
        }

        /** Validates the date rules without building (used to check availability first). */
        public DateRange stay() {
            return DateRange.of(checkIn, checkOut);
        }

        public Booking build() {
            List<String> missing = new ArrayList<>();
            if (id == null) missing.add("id");
            if (guest == null) missing.add("guest");
            if (room == null) missing.add("room");
            if (checkIn == null) missing.add("check-in date");
            if (checkOut == null) missing.add("check-out date");
            if (bookedOn == null) missing.add("booking date");
            if (quoter == null) missing.add("price quoter");
            if (!missing.isEmpty()) {
                throw new InvalidBookingException("Booking is missing: " + String.join(", ", missing));
            }
            DateRange stay = stay();
            if (checkIn.isBefore(bookedOn)) {
                throw new InvalidBookingException("Check-in date " + checkIn + " is in the past (today is "
                        + bookedOn + ")");
            }
            PriceQuote quote = quoter.quote(room, guest, stay, Collections.unmodifiableSet(extras));
            return new Booking(this, stay, quote);
        }
    }
}
