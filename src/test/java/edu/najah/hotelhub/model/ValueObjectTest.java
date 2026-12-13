package edu.najah.hotelhub.model;

import edu.najah.hotelhub.exception.InvalidDateRangeException;
import edu.najah.hotelhub.exception.InvalidEmailException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValueObjectTest {

    private static LocalDate d(int m, int day) {
        return LocalDate.of(2027, m, day);
    }

    @Test
    void moneyIsAlwaysScaleTwoHalfUp() {
        assertEquals("1702.56", Money.of(new BigDecimal("1702.5552")).toString());
        assertEquals("0.01", Money.of(new BigDecimal("0.005")).toString());
        assertEquals(Money.of("10"), Money.of("10.00"));
    }

    @Test
    void nightsAreDaysBetweenDates() {
        assertEquals(3, DateRange.of(d(3, 10), d(3, 13)).nights());
    }

    @Test
    void checkOutMustBeAfterCheckIn() {
        assertThrows(InvalidDateRangeException.class, () -> DateRange.of(d(3, 10), d(3, 10)));
        assertThrows(InvalidDateRangeException.class, () -> DateRange.of(d(3, 10), d(3, 9)));
    }

    @Test
    void backToBackStaysDoNotOverlap() {
        DateRange first = DateRange.of(d(3, 10), d(3, 13));
        assertFalse(first.overlaps(DateRange.of(d(3, 13), d(3, 15))));
        assertTrue(first.overlaps(DateRange.of(d(3, 12), d(3, 14))));
        assertTrue(first.overlaps(DateRange.of(d(3, 1), d(3, 30))));
    }

    @Test
    void nightsWithinMonthAreClipped() {
        DateRange stay = DateRange.of(d(3, 30), d(4, 3));
        assertEquals(2, stay.nightsWithin(YearMonth.of(2027, 3)));
        assertEquals(2, stay.nightsWithin(YearMonth.of(2027, 4)));
    }

    @Test
    void emailIsValidated() {
        assertThrows(InvalidEmailException.class, () -> Email.of("ahmad.mail.com"));
        assertThrows(InvalidEmailException.class, () -> Email.of("ahmad@mail"));
        assertEquals("ahmad@mail.com", Email.of(" Ahmad@Mail.com ").value());
    }
}
