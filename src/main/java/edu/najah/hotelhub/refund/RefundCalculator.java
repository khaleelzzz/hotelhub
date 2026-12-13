package edu.najah.hotelhub.refund;

import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.Money;

import java.time.LocalDate;

/** Computes how much of a paid booking is given back when it is cancelled on {@code today}. */
public interface RefundCalculator {

    Money refundFor(Booking booking, LocalDate today);
}
