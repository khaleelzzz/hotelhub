package edu.najah.hotelhub.payment;

import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.model.PaymentReceipt;
import edu.najah.hotelhub.model.RefundReceipt;

/**
 * «Target» of the Adapter pattern: the only payment API the rest of HotelHub knows.
 * Implementations throw only {@link edu.najah.hotelhub.exception.PaymentDeclinedException} or
 * {@link edu.najah.hotelhub.exception.PaymentFailedException}; SDK codes never leak out.
 */
public interface PaymentGateway {

    String providerName();

    PaymentReceipt charge(String reference, Money amount);

    RefundReceipt refund(PaymentReceipt original, Money amount);
}
