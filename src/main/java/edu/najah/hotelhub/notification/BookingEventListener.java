package edu.najah.hotelhub.notification;

/** «Observer». */
@FunctionalInterface
public interface BookingEventListener {
    void onEvent(BookingEvent event);
}
