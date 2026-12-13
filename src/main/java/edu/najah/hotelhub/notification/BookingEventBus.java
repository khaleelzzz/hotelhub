package edu.najah.hotelhub.notification;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** «Subject»: listeners subscribe to every event or to one event type. */
public class BookingEventBus implements BookingEventPublisher {

    private final List<BookingEventListener> allEvents = new ArrayList<>();
    private final Map<BookingEventType, List<BookingEventListener>> byType = new EnumMap<>(BookingEventType.class);

    public void subscribe(BookingEventListener listener) {
        allEvents.add(listener);
    }

    public void subscribe(BookingEventType type, BookingEventListener listener) {
        byType.computeIfAbsent(type, t -> new ArrayList<>()).add(listener);
    }

    @Override
    public void publish(BookingEvent event) {
        byType.getOrDefault(event.type(), List.of()).forEach(l -> l.onEvent(event));
        allEvents.forEach(l -> l.onEvent(event));
    }
}
