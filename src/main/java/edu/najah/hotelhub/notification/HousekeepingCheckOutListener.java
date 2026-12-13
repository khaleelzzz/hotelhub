package edu.najah.hotelhub.notification;

import edu.najah.hotelhub.service.HousekeepingService;

/** «ConcreteObserver» subscribed to CHECKED_OUT: creates the cleaning task. */
public class HousekeepingCheckOutListener implements BookingEventListener {

    private final HousekeepingService housekeeping;

    public HousekeepingCheckOutListener(HousekeepingService housekeeping) {
        this.housekeeping = housekeeping;
    }

    @Override
    public void onEvent(BookingEvent event) {
        housekeeping.createTask(event.roomNumber(), event.bookingId());
    }
}
