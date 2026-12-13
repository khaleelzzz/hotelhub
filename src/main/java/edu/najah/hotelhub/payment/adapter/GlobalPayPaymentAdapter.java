package edu.najah.hotelhub.payment.adapter;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.GlobalPayGateway.GlobalPayException;
import edu.najah.hotelhub.exception.PaymentDeclinedException;
import edu.najah.hotelhub.exception.PaymentFailedException;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.model.PaymentReceipt;
import edu.najah.hotelhub.model.RefundReceipt;
import edu.najah.hotelhub.payment.PaymentGateway;

/**
 * «Adapter» for GlobalPayGateway: passes BigDecimal amounts and translates its checked
 * GlobalPayException into HotelHub's unchecked payment exceptions.
 */
public class GlobalPayPaymentAdapter implements PaymentGateway {

    private static final String DECLINED_PREFIX = "DECLINED";
    private static final String OVER_LIMIT = "over limit";

    private final GlobalPayGateway gateway;
    private final String apiToken;
    private final String currency;

    public GlobalPayPaymentAdapter(GlobalPayGateway gateway, String apiToken, String currency) {
        this.gateway = gateway;
        this.apiToken = apiToken;
        this.currency = currency;
    }

    @Override
    public String providerName() {
        return "GlobalPay";
    }

    @Override
    public PaymentReceipt charge(String reference, Money amount) {
        try {
            String transactionId = gateway.charge(apiToken, amount.toBigDecimal(), currency, reference);
            return new PaymentReceipt(providerName(), transactionId, amount);
        } catch (GlobalPayException e) {
            throw translate(e, "payment of " + amount);
        }
    }

    @Override
    public RefundReceipt refund(PaymentReceipt original, Money amount) {
        try {
            gateway.refund(apiToken, original.transactionId(), amount.toBigDecimal());
            return new RefundReceipt(providerName(), original.transactionId() + "-R", amount);
        } catch (GlobalPayException e) {
            throw translate(e, "refund of " + amount);
        }
    }

    private RuntimeException translate(GlobalPayException e, String what) {
        String message = String.valueOf(e.getMessage());
        if (message.contains(OVER_LIMIT)) {
            return new PaymentDeclinedException("GlobalPay declined the " + what
                    + ": the amount is above GlobalPay's transaction limit of 3,000.00");
        }
        if (message.startsWith(DECLINED_PREFIX)) {
            return new PaymentDeclinedException("GlobalPay declined the " + what + ": the amount is invalid");
        }
        return new PaymentFailedException("GlobalPay could not process the " + what + " (provider error)");
    }
}
