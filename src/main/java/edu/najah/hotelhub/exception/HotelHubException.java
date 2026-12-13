package edu.najah.hotelhub.exception;

/** Base class of every business-rule violation in HotelHub. */
public abstract class HotelHubException extends RuntimeException {
    protected HotelHubException(String message) {
        super(message);
    }
}
