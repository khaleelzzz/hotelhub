package edu.najah.hotelhub.exception;

public class UnknownProviderException extends HotelHubException {
    public UnknownProviderException(String kind, String name) {
        super("Unknown " + kind + ": \"" + name + "\"");
    }
}
