package edu.najah.hotelhub.payment.adapter;

import com.thirdparty.PayFastClient;
import edu.najah.hotelhub.exception.PaymentDeclinedException;
import edu.najah.hotelhub.exception.PaymentFailedException;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.model.PaymentReceipt;
import edu.najah.hotelhub.model.RefundReceipt;
import edu.najah.hotelhub.payment.PaymentGateway;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * «Adapter» for PayFastClient: converts Money to cents and translates its integer result codes
 * (0 = ok, 402 = invalid amount, 451 = over the 5,000.00 limit) into HotelHub exceptions.
 * PayFast returns no transaction id, so the adapter issues its own reference.
 */
public class PayFastPaymentAdapter implements PaymentGateway {

    private static final int SUCCESS = 0;
    private static final Map<Integer, String> DECLINE_REASONS = Map.of(
            402, "the amount is invalid",
            451, "the amount is above PayFast's transaction limit of 5,000.00");

    private final PayFastClient client;
    private final String merchantKey;
    private final String currency;
    private final AtomicLong sequence = new AtomicLong();

    public PayFastPaymentAdapter(PayFastClient client, String merchantKey, String currency) {
        this.client = client;
        this.merchantKey = merchantKey;
        this.currency = currency;
    }

    @Override
    public String providerName() {
        return "PayFast";
    }

    @Override
    public PaymentReceipt charge(String reference, Money amount) {
        int code = client.makeTxn(merchantKey, toCents(amount), currency);
        ensureSuccess(code, "payment of " + amount);
        return new PaymentReceipt(providerName(), "PF-" + reference + "-" + sequence.incrementAndGet(), amount);
    }

    @Override
    public RefundReceipt refund(PaymentReceipt original, Money amount) {
        int code = client.reverseTxn(merchantKey, toCents(amount));
        ensureSuccess(code, "refund of " + amount);
        return new RefundReceipt(providerName(), original.transactionId() + "-R", amount);
    }

    private void ensureSuccess(int code, String what) {
        if (code == SUCCESS) {
            return;
        }
        String reason = DECLINE_REASONS.get(code);
        if (reason == null) {
            throw new PaymentFailedException("PayFast could not process the " + what + " (provider error)");
        }
        throw new PaymentDeclinedException("PayFast declined the " + what + ": " + reason);
    }

    private static long toCents(Money amount) {
        return amount.toBigDecimal().movePointRight(2).longValueExact();
    }
}
