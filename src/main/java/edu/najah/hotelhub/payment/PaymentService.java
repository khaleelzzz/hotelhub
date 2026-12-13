package edu.najah.hotelhub.payment;

import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.model.PaymentReceipt;
import edu.najah.hotelhub.model.RefundReceipt;

/** Charges through the active gateway; refunds through the original one. */
public class PaymentService {

    private final PaymentGatewaySelector gateways;

    public PaymentService(PaymentGatewaySelector gateways) {
        this.gateways = gateways;
    }

    public PaymentReceipt charge(Booking booking) {
        return gateways.active().charge(booking.id(), booking.total());
    }

    public RefundReceipt refund(PaymentReceipt original, Money amount) {
        return gateways.byProviderName(original.provider()).refund(original, amount);
    }
}
