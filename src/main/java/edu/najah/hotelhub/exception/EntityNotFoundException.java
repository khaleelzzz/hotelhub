package edu.najah.hotelhub.exception;

public class EntityNotFoundException extends HotelHubException {
    public EntityNotFoundException(String kind, String id) {
        super(kind + " " + id + " not found");
    }
}
