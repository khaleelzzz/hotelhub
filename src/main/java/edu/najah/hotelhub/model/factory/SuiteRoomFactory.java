package edu.najah.hotelhub.model.factory;

import edu.najah.hotelhub.model.Room;
import edu.najah.hotelhub.model.RoomStatus;
import edu.najah.hotelhub.model.SuiteRoom;

public class SuiteRoomFactory implements RoomFactory {
    @Override
    public String typeCode() {
        return "SUITE";
    }

    @Override
    public Room createRoom(String number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}
