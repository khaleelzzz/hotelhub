package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.Money;

import java.util.Objects;

/** «Decorator» base: adds one extra's charge to whatever it wraps. */
public abstract class ExtraChargeDecorator implements PriceCalculator {

    private final PriceCalculator inner;

    protected ExtraChargeDecorator(PriceCalculator inner) {
        this.inner = Objects.requireNonNull(inner);
    }

    protected abstract Money extraCharge(DateRange stay);

    protected abstract String label();

    @Override
    public Money subtotal(DateRange stay) {
        return inner.subtotal(stay).plus(extraCharge(stay));
    }

    @Override
    public String describe(DateRange stay) {
        return inner.describe(stay) + " + " + label() + " " + extraCharge(stay);
    }
}
