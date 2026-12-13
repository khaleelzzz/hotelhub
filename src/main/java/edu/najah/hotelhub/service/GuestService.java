package edu.najah.hotelhub.service;

import edu.najah.hotelhub.exception.EntityNotFoundException;
import edu.najah.hotelhub.model.Email;
import edu.najah.hotelhub.model.Guest;
import edu.najah.hotelhub.model.MembershipLevel;
import edu.najah.hotelhub.model.PhoneNumber;
import edu.najah.hotelhub.repository.GuestRepository;

import java.util.List;

public class GuestService {

    private final GuestRepository guests;

    public GuestService(GuestRepository guests) {
        this.guests = guests;
    }

    /** @param phone may be null or blank (no SMS will be sent) */
    public Guest register(String name, String email, String phone, MembershipLevel level) {
        PhoneNumber phoneNumber = phone == null || phone.isBlank() ? null : PhoneNumber.of(phone);
        Guest guest = new Guest(guests.nextId(), name, Email.of(email), phoneNumber, level);
        guests.save(guest);
        return guest;
    }

    public Guest find(String id) {
        return guests.findById(id).orElseThrow(() -> new EntityNotFoundException("Guest", id));
    }

    public List<Guest> all() {
        return guests.findAll();
    }
}
