package edu.najah.hotelhub.audit;

import java.util.List;

public interface AuditLog {

    void record(String category, String message);

    List<AuditEntry> entries();
}
