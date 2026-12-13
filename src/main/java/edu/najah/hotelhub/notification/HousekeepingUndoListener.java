package edu.najah.hotelhub.notification;

import edu.najah.hotelhub.service.HousekeepingService;

/** «ConcreteObserver» subscribed to CHECK_OUT_UNDONE: removes the cleaning task again. */
public class HousekeepingUndoListener implements BookingEventListener {

    private final HousekeepingService housekeeping;

    public HousekeepingUndoListener(HousekeepingService housekeeping) {
        this.housekeeping = housekeeping;
    }

    @Override
    public void onEvent(BookingEvent event) {
        housekeeping.removeOpenTask(event.bookingId());
    }
}
