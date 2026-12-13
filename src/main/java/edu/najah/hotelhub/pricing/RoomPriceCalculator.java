package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.Money;
import edu.najah.hotelhub.model.Room;

/** «Decorator» concrete component: the room's own charges. */
public class RoomPriceCalculator implements PriceCalculator {

    private final Room room;

    public RoomPriceCalculator(Room room) {
        this.room = room;
    }

    @Override
    public Money subtotal(DateRange stay) {
        return room.chargesFor(stay.nights());
    }

    @Override
    public String describe(DateRange stay) {
        return room.typeName() + " room x" + stay.nights() + " nights = " + subtotal(stay);
    }
}
