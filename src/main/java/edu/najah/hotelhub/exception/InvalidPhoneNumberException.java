package edu.najah.hotelhub.exception;

public class InvalidPhoneNumberException extends HotelHubException {
    public InvalidPhoneNumberException(String phone) {
        super("Invalid phone number: \"" + phone + "\"");
    }
}
