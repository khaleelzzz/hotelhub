package edu.najah.hotelhub.notification;

import edu.najah.hotelhub.audit.AuditLog;

/** «ConcreteObserver»: records every booking event. */
public class AuditLogListener implements BookingEventListener {

    private final AuditLog auditLog;

    public AuditLogListener(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Override
    public void onEvent(BookingEvent event) {
        auditLog.record("EVENT", event.summary());
    }
}
