package edu.najah.hotelhub.repository;

import edu.najah.hotelhub.exception.RoomFileFormatException;
import edu.najah.hotelhub.exception.UnknownRoomTypeException;
import edu.najah.hotelhub.model.Room;
import edu.najah.hotelhub.model.RoomStatus;
import edu.najah.hotelhub.model.factory.DoubleRoomFactory;
import edu.najah.hotelhub.model.factory.RoomFactoryRegistry;
import edu.najah.hotelhub.model.factory.SingleRoomFactory;
import edu.najah.hotelhub.model.factory.SuiteRoomFactory;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RoomFileLoaderTest {

    private final RoomFileLoader loader = new RoomFileLoader(new RoomFactoryRegistry(
            List.of(new SingleRoomFactory(), new DoubleRoomFactory(), new SuiteRoomFactory())));

    @Test
    void loadsTheProvidedRoomsFile() {
        List<Room> rooms = loader.load(Path.of("rooms.txt"));
        assertEquals(8, rooms.size());
        Room room302 = rooms.stream().filter(r -> r.number().equals("302")).findFirst().orElseThrow();
        assertEquals("Suite", room302.typeName());
        assertEquals(RoomStatus.MAINTENANCE, room302.status());
    }

    @Test
    void rejectsUnknownTypesAndBadLines() {
        assertThrows(UnknownRoomTypeException.class, () -> loader.parse(List.of("PENTHOUSE;401")));
        assertThrows(RoomFileFormatException.class, () -> loader.parse(List.of("SINGLE")));
        assertThrows(RoomFileFormatException.class, () -> loader.parse(List.of("SINGLE;101;BROKEN")));
    }
}
