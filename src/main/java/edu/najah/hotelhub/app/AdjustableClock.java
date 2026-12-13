package edu.najah.hotelhub.app;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** A Clock whose "today" can be set, so date rules can be demonstrated on any date. */
public class AdjustableClock extends Clock {

    private final ZoneId zone;
    private Instant instant;

    public AdjustableClock(LocalDate today, ZoneId zone) {
        this.zone = zone;
        setDate(today);
    }

    public final void setDate(LocalDate today) {
        this.instant = today.atTime(12, 0).atZone(zone).toInstant();
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new AdjustableClock(LocalDate.ofInstant(instant, this.zone), zone);
    }

    @Override
    public Instant instant() {
        return instant;
    }
}
