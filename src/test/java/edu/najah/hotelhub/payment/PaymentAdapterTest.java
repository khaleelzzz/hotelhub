package edu.najah.hotelhub.payment;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import edu.najah.hotelhub.exception.PaymentDeclinedException;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.payment.adapter.GlobalPayPaymentAdapter;
import edu.najah.hotelhub.payment.adapter.PayFastPaymentAdapter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentAdapterTest {

    private final PaymentGateway payFast = new PayFastPaymentAdapter(new PayFastClient(), "key", "USD");
    private final PaymentGateway globalPay = new GlobalPayPaymentAdapter(new GlobalPayGateway(), "token", "USD");

    @Test
    void limitsAreTranslatedIntoDeclines() {
        assertEquals("PayFast", payFast.charge("B-1", Money.of("5000.00")).provider());
        assertThrows(PaymentDeclinedException.class, () -> payFast.charge("B-1", Money.of("5000.01")));
        assertEquals("GlobalPay", globalPay.charge("B-1", Money.of("3000.00")).provider());
        assertThrows(PaymentDeclinedException.class, () -> globalPay.charge("B-1", Money.of("3000.01")));
    }

    @Test
    void invalidAmountsAreDeclined() {
        assertThrows(PaymentDeclinedException.class, () -> payFast.charge("B-1", Money.ZERO));
        assertThrows(PaymentDeclinedException.class, () -> globalPay.charge("B-1", Money.ZERO));
    }
}
