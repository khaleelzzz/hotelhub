package edu.najah.hotelhub.model;

import edu.najah.hotelhub.exception.InvalidDateRangeException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Immutable half-open stay interval [checkIn, checkOut). */
public final class DateRange {

    private final LocalDate checkIn;
    private final LocalDate checkOut;

    private DateRange(LocalDate checkIn, LocalDate checkOut) {
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public static DateRange of(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new InvalidDateRangeException("Check-in and check-out dates are required");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidDateRangeException(
                    "Check-out (" + checkOut + ") must be after check-in (" + checkIn + ")");
        }
        return new DateRange(checkIn, checkOut);
    }

    public LocalDate checkIn() {
        return checkIn;
    }

    public LocalDate checkOut() {
        return checkOut;
    }

    public int nights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    /** True if the two stays share at least one night. Back-to-back stays do not overlap. */
    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }

    /** Number of this stay's nights that fall inside the given month. */
    public int nightsWithin(YearMonth month) {
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.plusMonths(1).atDay(1);
        LocalDate from = checkIn.isAfter(monthStart) ? checkIn : monthStart;
        LocalDate to = checkOut.isBefore(monthEnd) ? checkOut : monthEnd;
        return from.isBefore(to) ? (int) ChronoUnit.DAYS.between(from, to) : 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DateRange other = (DateRange) o;
        return checkIn.equals(other.checkIn) && checkOut.equals(other.checkOut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(checkIn, checkOut);
    }

    @Override
    public String toString() {
        return checkIn + " -> " + checkOut + " (" + nights() + " nights)";
    }
}
