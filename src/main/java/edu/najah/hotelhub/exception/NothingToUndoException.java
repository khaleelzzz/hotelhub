package edu.najah.hotelhub.exception;

public class NothingToUndoException extends HotelHubException {
    public NothingToUndoException(String what) {
        super("Nothing to " + what);
    }
}
