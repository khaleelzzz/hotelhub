package edu.najah.hotelhub.notification;

/** «ConcreteObserver»: emails the guest about every booking event. */
public class EmailNotificationListener implements BookingEventListener {

    private final EmailSender sender;

    public EmailNotificationListener(EmailSender sender) {
        this.sender = sender;
    }

    @Override
    public void onEvent(BookingEvent event) {
        sender.send(event.guest().email(), "Booking " + event.bookingId() + " " + event.type().description(),
                "Dear " + event.guest().name() + ", " + event.summary());
    }
}
