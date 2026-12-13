package edu.najah.hotelhub.notification;

/** What happened to a booking. Undo events let listeners reverse their side effects. */
public enum BookingEventType {
    CREATED("created"),
    CONFIRMED("confirmed (payment received)"),
    PAYMENT_DECLINED("payment was declined"),
    CHECKED_IN("checked in"),
    CHECKED_OUT("checked out"),
    CANCELLED("cancelled"),
    NO_SHOW("marked as no-show"),
    CREATION_UNDONE("withdrawn (creation undone)"),
    CHECK_IN_UNDONE("returned to CONFIRMED (check-in undone)"),
    CHECK_OUT_UNDONE("returned to CHECKED_IN (check-out undone)"),
    CANCELLATION_UNDONE("reinstated (cancellation undone)");

    private final String description;

    BookingEventType(String description) {
        this.description = description;
    }

    public String description() {
        return description;
    }
}
