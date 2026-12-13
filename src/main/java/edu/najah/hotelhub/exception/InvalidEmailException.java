package edu.najah.hotelhub.exception;

public class InvalidEmailException extends HotelHubException {
    public InvalidEmailException(String email) {
        super("Invalid email address: \"" + email + "\"");
    }
}
