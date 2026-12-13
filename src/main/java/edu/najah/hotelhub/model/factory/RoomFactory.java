package edu.najah.hotelhub.model.factory;

import edu.najah.hotelhub.model.Room;
import edu.najah.hotelhub.model.RoomStatus;

/** «Factory Method» creator: one concrete factory per room type. */
public interface RoomFactory {

    /** The TYPE token used in rooms.txt, e.g. "SUITE". */
    String typeCode();

    Room createRoom(String number, RoomStatus status);
}
