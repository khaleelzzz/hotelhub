package edu.najah.hotelhub.repository;

import edu.najah.hotelhub.model.Guest;

import java.util.List;
import java.util.Optional;

public interface GuestRepository {

    String nextId();

    void save(Guest guest);

    Optional<Guest> findById(String id);

    List<Guest> findAll();
}
