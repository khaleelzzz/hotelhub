package edu.najah.hotelhub.model.factory;

import edu.najah.hotelhub.model.Room;
import edu.najah.hotelhub.model.RoomStatus;
import edu.najah.hotelhub.model.SingleRoom;

public class SingleRoomFactory implements RoomFactory {
    @Override
    public String typeCode() {
        return "SINGLE";
    }

    @Override
    public Room createRoom(String number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}
