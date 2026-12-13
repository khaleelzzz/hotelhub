package edu.najah.hotelhub.notification;

/** What services depend on to announce booking events (they never see concrete listeners). */
public interface BookingEventPublisher {
    void publish(BookingEvent event);
}
