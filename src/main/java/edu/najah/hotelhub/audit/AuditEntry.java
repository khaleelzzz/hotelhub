package edu.najah.hotelhub.audit;

import java.time.LocalDate;

public record AuditEntry(int sequence, LocalDate date, String category, String message) {
    @Override
    public String toString() {
        return String.format("#%03d %s %-8s %s", sequence, date, category, message);
    }
}
