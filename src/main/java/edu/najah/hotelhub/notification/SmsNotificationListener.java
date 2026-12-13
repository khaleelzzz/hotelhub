package edu.najah.hotelhub.notification;

/** «ConcreteObserver»: texts the guest, only if they gave a phone number. */
public class SmsNotificationListener implements BookingEventListener {

    private final SmsSender sender;

    public SmsNotificationListener(SmsSender sender) {
        this.sender = sender;
    }

    @Override
    public void onEvent(BookingEvent event) {
        event.guest().phone().ifPresent(phone ->
                sender.send(phone, "HotelHub: booking " + event.bookingId() + " " + event.type().description()));
    }
}
