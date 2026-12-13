package edu.najah.hotelhub.repository.memory;

import edu.najah.hotelhub.model.Room;
import edu.najah.hotelhub.repository.RoomRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRoomRepository implements RoomRepository {

    private final Map<String, Room> rooms = new LinkedHashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.number(), room);
    }

    @Override
    public Optional<Room> findByNumber(String number) {
        return Optional.ofNullable(rooms.get(number));
    }

    @Override
    public List<Room> findAll() {
        return List.copyOf(rooms.values());
    }
}
