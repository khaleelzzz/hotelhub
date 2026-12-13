package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.Guest;

/** What a pricing policy may look at. */
public record PricingContext(Guest guest, DateRange stay) {
}
