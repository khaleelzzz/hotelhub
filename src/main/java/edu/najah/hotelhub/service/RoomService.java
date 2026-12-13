package edu.najah.hotelhub.service;

import edu.najah.hotelhub.exception.EntityNotFoundException;
import edu.najah.hotelhub.model.Room;
import edu.najah.hotelhub.repository.RoomRepository;

import java.util.List;

public class RoomService {

    private final RoomRepository rooms;

    public RoomService(RoomRepository rooms) {
        this.rooms = rooms;
    }

    public List<Room> all() {
        return rooms.findAll();
    }

    public Room find(String number) {
        return rooms.findByNumber(number).orElseThrow(() -> new EntityNotFoundException("Room", number));
    }

    public void startMaintenance(String number) {
        find(number).startMaintenance();
    }

    public void endMaintenance(String number) {
        find(number).endMaintenance();
    }
}
