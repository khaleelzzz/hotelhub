package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.Money;

public class AirportPickupDecorator extends ExtraChargeDecorator {

    static final Money ONCE = Money.of(20);

    public AirportPickupDecorator(PriceCalculator inner) {
        super(inner);
    }

    @Override
    protected Money extraCharge(DateRange stay) {
        return ONCE;
    }

    @Override
    protected String label() {
        return "airport pickup";
    }
}
