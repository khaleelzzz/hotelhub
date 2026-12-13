package edu.najah.hotelhub.repository;

import edu.najah.hotelhub.exception.RoomFileFormatException;
import edu.najah.hotelhub.exception.UnknownRoomTypeException;
import edu.najah.hotelhub.model.Room;
import edu.najah.hotelhub.model.RoomStatus;
import edu.najah.hotelhub.model.factory.RoomFactory;
import edu.najah.hotelhub.model.factory.RoomFactoryRegistry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reads rooms.txt (TYPE;NUMBER[;STATUS]) and asks the registered «Factory Method» for each type.
 * Adding a room type never changes this class.
 */
public class RoomFileLoader {

    private final RoomFactoryRegistry factories;

    public RoomFileLoader(RoomFactoryRegistry factories) {
        this.factories = factories;
    }

    public List<Room> load(Path file) {
        try {
            return parse(Files.readAllLines(file));
        } catch (IOException e) {
            throw new RoomFileFormatException("Cannot read rooms file " + file + ": " + e.getMessage());
        }
    }

    public List<Room> parse(List<String> lines) {
        List<Room> rooms = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            rooms.add(parseLine(line, i + 1));
        }
        return rooms;
    }

    private Room parseLine(String line, int lineNumber) {
        String[] parts = line.split(";");
        if (parts.length < 2 || parts.length > 3 || parts[1].isBlank()) {
            throw new RoomFileFormatException("Line " + lineNumber + " must be TYPE;NUMBER[;STATUS]: " + line);
        }
        RoomFactory factory = factories.forType(parts[0])
                .orElseThrow(() -> new UnknownRoomTypeException(parts[0], lineNumber));
        RoomStatus status = parts.length == 3 ? parseStatus(parts[2], lineNumber) : RoomStatus.AVAILABLE;
        return factory.createRoom(parts[1].trim(), status);
    }

    private RoomStatus parseStatus(String raw, int lineNumber) {
        try {
            return RoomStatus.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new RoomFileFormatException("Unknown room status \"" + raw + "\" on line " + lineNumber);
        }
    }
}
