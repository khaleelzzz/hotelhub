package edu.najah.hotelhub.repository.memory;

import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.repository.BookingRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> bookings = new LinkedHashMap<>();
    private int sequence;

    @Override
    public String nextId() {
        return String.format("B-%04d", ++sequence);
    }

    @Override
    public void save(Booking booking) {
        bookings.put(booking.id(), booking);
    }

    @Override
    public void remove(String id) {
        bookings.remove(id);
    }

    @Override
    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public List<Booking> findByRoom(String roomNumber) {
        return bookings.values().stream().filter(b -> b.room().number().equals(roomNumber)).toList();
    }

    @Override
    public List<Booking> findAll() {
        return List.copyOf(bookings.values());
    }
}
