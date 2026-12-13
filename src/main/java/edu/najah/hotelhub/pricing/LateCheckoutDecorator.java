package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.Money;

public class LateCheckoutDecorator extends ExtraChargeDecorator {

    static final Money ONCE = Money.of(25);

    public LateCheckoutDecorator(PriceCalculator inner) {
        super(inner);
    }

    @Override
    protected Money extraCharge(DateRange stay) {
        return ONCE;
    }

    @Override
    protected String label() {
        return "late checkout";
    }
}
