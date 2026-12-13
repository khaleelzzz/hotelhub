package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.Money;

public class ExtraBedDecorator extends ExtraChargeDecorator {

    static final Money PER_NIGHT = Money.of(15);

    public ExtraBedDecorator(PriceCalculator inner) {
        super(inner);
    }

    @Override
    protected Money extraCharge(DateRange stay) {
        return PER_NIGHT.times(stay.nights());
    }

    @Override
    protected String label() {
        return "extra bed";
    }
}
