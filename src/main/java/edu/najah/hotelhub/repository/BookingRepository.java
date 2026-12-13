package edu.najah.hotelhub.repository;

import edu.najah.hotelhub.model.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {

    String nextId();

    void save(Booking booking);

    void remove(String id);

    Optional<Booking> findById(String id);

    List<Booking> findByRoom(String roomNumber);

    List<Booking> findAll();
}
