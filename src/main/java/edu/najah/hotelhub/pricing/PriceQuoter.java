package edu.najah.hotelhub.pricing;

import edu.najah.hotelhub.model.BookingExtra;
import edu.najah.hotelhub.model.DateRange;
import edu.najah.hotelhub.model.Guest;
import edu.najah.hotelhub.model.PriceQuote;
import edu.najah.hotelhub.model.Room;

import java.util.Collection;

/** What the booking builder needs to price a new booking. */
public interface PriceQuoter {

    PriceQuote quote(Room room, Guest guest, DateRange stay, Collection<BookingExtra> extras);
}
