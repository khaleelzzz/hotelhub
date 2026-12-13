package edu.najah.hotelhub.audit;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InMemoryAuditLog implements AuditLog {

    private final Clock clock;
    private final List<AuditEntry> entries = new ArrayList<>();

    public InMemoryAuditLog(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void record(String category, String message) {
        entries.add(new AuditEntry(entries.size() + 1, LocalDate.now(clock), category, message));
    }

    @Override
    public List<AuditEntry> entries() {
        return Collections.unmodifiableList(entries);
    }
}
