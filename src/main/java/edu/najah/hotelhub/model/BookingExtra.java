package edu.najah.hotelhub.model;

import edu.najah.hotelhub.pricing.AirportPickupDecorator;
import edu.najah.hotelhub.pricing.ExtraBedDecorator;
import edu.najah.hotelhub.pricing.LateCheckoutDecorator;
import edu.najah.hotelhub.pricing.PriceCalculator;

import java.util.function.UnaryOperator;

/** Optional paid extras. Each one knows which «Decorator» wraps the price calculator. */
public enum BookingExtra {
    EXTRA_BED("Extra bed", ExtraBedDecorator::new),
    AIRPORT_PICKUP("Airport pickup", AirportPickupDecorator::new),
    LATE_CHECKOUT("Late checkout", LateCheckoutDecorator::new);

    private final String label;
    private final UnaryOperator<PriceCalculator> decorator;

    BookingExtra(String label, UnaryOperator<PriceCalculator> decorator) {
        this.label = label;
        this.decorator = decorator;
    }

    public String label() {
        return label;
    }

    public PriceCalculator decorate(PriceCalculator inner) {
        return decorator.apply(inner);
    }
}
