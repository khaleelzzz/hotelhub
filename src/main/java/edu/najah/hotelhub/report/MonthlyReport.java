package edu.najah.hotelhub.report;

import edu.najah.hotelhub.model.Money;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlyReport(YearMonth month, int roomCount, int daysInMonth, int bookedRoomNights,
                            BigDecimal occupancyRate, Money grossRevenue, Money refunds, Money revenue,
                            int countedBookings) {
}
