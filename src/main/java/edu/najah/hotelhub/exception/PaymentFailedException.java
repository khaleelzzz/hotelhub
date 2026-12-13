package edu.najah.hotelhub.exception;

/** Technical/unexpected provider failure, translated from SDK-specific errors. */
public class PaymentFailedException extends HotelHubException {
    public PaymentFailedException(String message) {
        super(message);
    }
}
