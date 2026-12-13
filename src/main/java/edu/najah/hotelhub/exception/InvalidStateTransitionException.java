package edu.najah.hotelhub.exception;

public class InvalidStateTransitionException extends HotelHubException {
    public InvalidStateTransitionException(String action, String currentState) {
        super("Invalid state transition: cannot " + action + " a booking that is " + currentState);
    }
}
