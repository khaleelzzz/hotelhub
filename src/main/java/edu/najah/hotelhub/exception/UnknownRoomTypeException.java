package edu.najah.hotelhub.exception;

public class UnknownRoomTypeException extends HotelHubException {
    public UnknownRoomTypeException(String type, int lineNumber) {
        super("Unknown room type \"" + type + "\" on line " + lineNumber + " of the rooms file");
    }
}
