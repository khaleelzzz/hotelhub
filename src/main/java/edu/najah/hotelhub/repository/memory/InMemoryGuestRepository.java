package edu.najah.hotelhub.repository.memory;

import edu.najah.hotelhub.model.Guest;
import edu.najah.hotelhub.repository.GuestRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryGuestRepository implements GuestRepository {

    private final Map<String, Guest> guests = new LinkedHashMap<>();
    private int sequence;

    @Override
    public String nextId() {
        return String.format("G-%03d", ++sequence);
    }

    @Override
    public void save(Guest guest) {
        guests.put(guest.id(), guest);
    }

    @Override
    public Optional<Guest> findById(String id) {
        return Optional.ofNullable(guests.get(id));
    }

    @Override
    public List<Guest> findAll() {
        return List.copyOf(guests.values());
    }
}
