package edu.najah.hotelhub.exception;

/** The provider refused the payment (e.g. over its transaction limit). The booking stays PENDING. */
public class PaymentDeclinedException extends HotelHubException {
    public PaymentDeclinedException(String message) {
        super(message);
    }
}
