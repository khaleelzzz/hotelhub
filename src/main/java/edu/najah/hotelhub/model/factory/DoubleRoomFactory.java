package edu.najah.hotelhub.model.factory;

import edu.najah.hotelhub.model.DoubleRoom;
import edu.najah.hotelhub.model.Room;
import edu.najah.hotelhub.model.RoomStatus;

public class DoubleRoomFactory implements RoomFactory {
    @Override
    public String typeCode() {
        return "DOUBLE";
    }

    @Override
    public Room createRoom(String number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}
