package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.Money;

/** «Decorator» component: computes the subtotal (room charges + extras) of a stay. */
public interface PriceCalculator {

    Money subtotal(DateRange stay);

    String describe(DateRange stay);
}
