package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.model.BookingExtra;
import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.Guest;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.model.PriceQuote;
import edu.najah.hotelhub.model.Room;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * Prices a stay in the required order: subtotal (decorated calculator) -> active policy
 * (strategy) -> VAT -> one final rounding to 2 dp HALF_UP.
 */
public class PricingService implements PriceQuoter {

    static final BigDecimal VAT_FACTOR = new BigDecimal("1.16");

    private final PricingPolicySelector policies;

    public PricingService(PricingPolicySelector policies) {
        this.policies = policies;
    }

    @Override
    public PriceQuote quote(Room room, Guest guest, DateRange stay, Collection<BookingExtra> extras) {
        PriceCalculator calculator = new RoomPriceCalculator(room);
        for (BookingExtra extra : extras) {
            calculator = extra.decorate(calculator);
        }
        Money subtotal = calculator.subtotal(stay);
        PricingPolicy policy = policies.active();
        BigDecimal adjusted = policy.apply(subtotal.toBigDecimal(), new PricingContext(guest, stay));
        Money total = Money.of(adjusted.multiply(VAT_FACTOR));
        return new PriceQuote(subtotal, total, policy.name(), calculator.describe(stay));
    }
}
