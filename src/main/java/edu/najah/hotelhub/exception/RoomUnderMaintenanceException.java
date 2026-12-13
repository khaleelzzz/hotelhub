package edu.najah.hotelhub.exception;

public class RoomUnderMaintenanceException extends RoomNotAvailableException {
    public RoomUnderMaintenanceException(String roomNumber) {
        super("Room " + roomNumber + " is under MAINTENANCE and cannot be booked");
    }
}
